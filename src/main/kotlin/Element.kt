/*
 * Copyright 2026 spacedvoid
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.github.spacedvoid.psj

import java.util.Locale

/**
 * Represents a single element, either a terminal or a non-terminal.
 */
sealed interface Element {
	/**
	 * The position of this element from the source code.
	 * Used for building error messages.
	 */
	val pos: Int
}

/**
 * Represents a single token(terminal): `id`, `num`, `literal`, and so on.
 */
data class Token(val type: Type, override val pos: Int): Element {
	enum class Type {
		NUM, CHARACTER, BOOLSTR, LITERAL,
		VTYPE, ID, IF, ELSE, WHILE, RETURN,
		CLASS, ADDSUB, MULTDIV, ASSIGN, COMP,
		SEMI, COMMA, LPAREN, RPAREN, LBRACE, RBRACE,
		END;

		override fun toString(): String = this.name.lowercase(Locale.ENGLISH)

		companion object {
			val values: Map<String, Type> = entries.associateBy { it.toString() }
		}
	}
}

/**
 * Represents a non-terminal, each having a list of children elements from a production.
 *
 * For example, a [Vdecl] has `[Token.VTYPE, Token.ID]` as its children.
 */
sealed interface NonTerminal: Element {
	/**
	 * The elements that consist this non-terminal by a production.
	 */
	val children: List<Element>
	override val pos: Int
		get() = this.children.lastOrNull()?.pos ?: -1

	/**
	 * Converts this non-terminal to an AST tree.
	 *
	 * Some non-terminals are not convertible by its own, returning [Nothing].
	 */
	fun toAST(): Tree

	data class Code(override val children: List<Element>): NonTerminal {
		override fun toAST(): CodeTree {
			val variables = mutableListOf<VariableTree>()
			val functions = mutableListOf<FunctionTree>()
			val classes = mutableListOf<ClassTree>()
			this.children.forEach {
				when(it) {
					is Vdecl -> variables += it.toAST()
					is FDecl -> functions += it.toAST()
					is Cdecl -> classes += it.toAST()
					is Code -> return@forEach
					else -> throw IllegalArgumentException("$it not allowed at top-level")
				}
			}
			return CodeTree(variables, functions, classes)
		}
	}

	data class Vdecl(override val children: List<Element>): NonTerminal {
		override fun toAST(): VariableTree = VariableTree((this.children[1] as? Assign)?.toAST()?.rhs)
	}

	data class Assign(override val children: List<Element>): NonTerminal {
		override fun toAST(): VariableAssignTree = VariableAssignTree((this.children[2] as RHS).toAST())
	}

	data class RHS(override val children: List<Element>): NonTerminal {
		override fun toAST(): ExpressionTree = when(val it = this.children[0]) {
			is Expr -> it.toAST()
			is Token -> when(it.type) {
				Token.Type.LITERAL -> LiteralTree
				Token.Type.CHARACTER -> CharacterTree
				Token.Type.BOOLSTR -> BooleanLiteralTree
				else -> throw IllegalStateException("Undefined expression: $it")
			}
			else -> throw IllegalStateException("Undefined expression: $it")
		}
	}

	data class Expr(override val children: List<Element>): NonTerminal {
		override fun toAST(): ExpressionTree {
			val md = this.children[0] as MDExpr
			return if(this.children.size == 1) md.toAST() else AddSubTree(md.toAST(), (this.children[2] as Expr).toAST())
		}
	}

	data class MDExpr(override val children: List<Element>): NonTerminal {
		override fun toAST(): ExpressionTree {
			val b = this.children[0] as BExpr
			return if(this.children.size == 1) b.toAST() else MultDivTree(b.toAST(), (this.children[2] as MDExpr).toAST())
		}
	}

	data class BExpr(override val children: List<Element>): NonTerminal {
		override fun toAST(): ExpressionTree = when(val it = (this.children[0] as Token).type) {
			Token.Type.LPAREN -> (this.children[1] as Expr).toAST()
			Token.Type.ID -> IdentifierTree
			Token.Type.NUM -> NumberTree
			else -> throw IllegalStateException("Unknown BEXPR starting with $it")
		}
	}

	data class FDecl(override val children: List<Element>): NonTerminal {
		override fun toAST(): FunctionTree {
			val block = (this.children[6] as Block).toAST()
			val returnTree = (this.children[7] as Return).toAST()
			val arg = this.children[3] as Arg
			if(arg.children.isEmpty()) return FunctionTree(listOf(), block, returnTree)
			val arguments = mutableListOf(VariableTree(null))
			var current = arg.children[2] as MoreArgs
			while(current.children.isNotEmpty()) {
				arguments += VariableTree(null)
				current = current.children[3] as MoreArgs
			}
			return FunctionTree(arguments, block, returnTree)
		}
	}

	data class Arg(override val children: List<Element>): NonTerminal {
		override fun toAST(): Nothing = throw IllegalStateException("Process this non-terminal from NonTerminal.FDecl")
	}

	data class MoreArgs(override val children: List<Element>): NonTerminal {
		override fun toAST(): Nothing = throw IllegalStateException("Process this non-terminal from NonTerminal.FDecl")
	}

	data class Block(override val children: List<Element>): NonTerminal {
		override fun toAST(): BlockTree {
			var current = this
			val statements = mutableListOf<StatementTree>()
			while(current.children.isNotEmpty()) {
				statements += (current.children[0] as Stmt).toAST()
				current = current.children[1] as Block
			}
			return BlockTree(statements)
		}
	}

	data class Stmt(override val children: List<Element>): NonTerminal {
		override fun toAST(): StatementTree = when(val it = this.children[0]) {
			is Vdecl -> it.toAST()
			is Assign -> it.toAST()
			is Token -> when(it.type) {
				Token.Type.IF -> IfTree(
					(this.children[2] as Cond).toAST(),
					(this.children[5] as Block).toAST(),
					(this.children[7] as Else).let {
						@Suppress("UNCHECKED_CAST")
						if(it.children.isEmpty()) null else (it.children[2] as Block).toAST()
					}
				)
				Token.Type.WHILE -> WhileTree(
					(this.children[2] as Cond).toAST(),
					(this.children[5] as Block).toAST()
				)
				else -> throw IllegalStateException("$it.type not allowed as start of statement")
			}
			else -> throw IllegalStateException("$it.type not allowed as start of statement")
		}
	}

	data class Cond(override val children: List<Element>): NonTerminal {
		override fun toAST(): BooleanTree {
			var current = this
			val booleans = mutableListOf<BooleanLiteralTree>()
			while(current.children.size == 3) {
				booleans += BooleanLiteralTree
				current = current.children[2] as Cond
			}
			booleans += BooleanLiteralTree
			return ConditionTree(booleans)
		}
	}

	data class Else(override val children: List<Element>): NonTerminal {
		override fun toAST(): Nothing = throw IllegalStateException("Process this non-terminal from NonTerminal.If")
	}

	data class Return(override val children: List<Element>): NonTerminal {
		override fun toAST(): ReturnTree = ReturnTree((this.children[1] as RHS).toAST())
	}

	data class Cdecl(override val children: List<Element>): NonTerminal {
		override fun toAST(): ClassTree {
			var current = this.children[3] as Odecl
			val variables = mutableListOf<VariableTree>()
			val functions = mutableListOf<FunctionTree>()
			while(current.children.isNotEmpty()) {
				when(val it = current.children[0]) {
					is Vdecl -> variables += it.toAST()
					is FDecl -> functions += it.toAST()
					else -> throw IllegalStateException("$it not allowed in class declaration")
				}
				current = current.children[1] as Odecl
			}
			return ClassTree(variables, functions)
		}
	}

	data class Odecl(override val children: List<Element>): NonTerminal {
		override fun toAST(): Nothing = throw IllegalStateException("Process this non-terminal from NonTerminal.Cdecl")
	}
}
