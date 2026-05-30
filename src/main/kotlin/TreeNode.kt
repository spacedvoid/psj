/*
 * Copyright 2026 spacedvoid
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.github.spacedvoid.psj

import java.io.PrintStream

/**
 * Represents a node in the AST.
 *
 * Many non-terminals that are not required to save its kind are omitted from the details.
 * For example, `comp` does not specify that it has variants like `==`, `!=`, `<=`, and so on,
 * and it is omitted from the [CompareTree].
 */
sealed interface Tree {
	/**
	 * Collection of all subtree nodes.
	 *
	 * Note that the iteration order may not match the source code's order.
	 *
	 * Used for testing purposes.
	 */
	val children: List<Tree?>

	/**
	 * Prints a formatted string representing this tree to [out], indented with [indent] number of tabs.
	 */
	fun printTo(out: PrintStream, indent: Int)
}

/**
 * Represents an expression.
 *
 * Corresponds to `RHS` and `EXPR` from the CFG.
 */
sealed interface ExpressionTree: Tree
/**
 * Represents a number.
 *
 * Corresponds to the `num` from the CFG.
 */
object NumberTree: ExpressionTree {
	override val children: List<Tree> = listOf()

	override fun printTo(out: PrintStream, indent: Int) {
		out.print("\t".repeat(indent))
		out.print("NumberLiteral")
	}
}
/**
 * Represents a literal.
 *
 * Corresponds to the `literal` from the CFG.
 */
object LiteralTree: ExpressionTree {
	override val children: List<Tree?> = listOf()

	override fun printTo(out: PrintStream, indent: Int) {
		out.print("\t".repeat(indent))
		out.print("StringLiteral")
	}
}
/**
 * Represents a character.
 *
 * Corresponds to the `character` from the CFG.
 */
object CharacterTree: ExpressionTree {
	override val children: List<Tree?> = listOf()

	override fun printTo(out: PrintStream, indent: Int) {
		out.print("\t".repeat(indent))
		out.print("CharacterLiteral")
	}
}
/**
 * Represents a boolean-valued expression.
 *
 * Corresponds to `boolstr` or `COND` from the CFG.
 */
sealed interface BooleanTree: ExpressionTree
/**
 * Represents a boolean value.
 *
 * Corresponds to the `boolstr` from the CFG.
 */
object BooleanLiteralTree: BooleanTree {
	override val children: List<Tree?> = listOf()

	override fun printTo(out: PrintStream, indent: Int) {
		out.print("\t".repeat(indent))
		out.print("BooleanLiteral")
	}
}
/**
 * Represents an identifier
 *
 * Corresponds to the `id` from the CFG.
 */
object IdentifierTree: ExpressionTree {
	override val children: List<Tree?> = listOf()

	override fun printTo(out: PrintStream, indent: Int) {
		out.print("\t".repeat(indent))
		out.print("Identifier")
	}
}
/**
 * Represents an addition/subtraction operation.
 *
 * Corresponds to the `addsub` from the CFG.
 */
data class AddSubTree(val left: ExpressionTree, val right: ExpressionTree): ExpressionTree {
	override val children: List<Tree?> = listOf(this.left, this.right)

	override fun printTo(out: PrintStream, indent: Int) {
		val tabs = "\t".repeat(indent)
		out.print(tabs)
		out.println("AddSub(")
		this.left.printTo(out, indent + 1)
		out.println(",")
		this.right.printTo(out, indent + 1)
		out.println()
		out.print(tabs)
		out.print(")")
	}
}
/**
 * Represents a multiplication/division operation.
 *
 * Corresponds to the `multdiv` from the CFG.
 */
data class MultDivTree(val left: ExpressionTree, val right: ExpressionTree): ExpressionTree {
	override val children: List<Tree?> = listOf(this.left, this.right)

	override fun printTo(out: PrintStream, indent: Int) {
		val tabs = "\t".repeat(indent)
		out.print(tabs)
		out.println("MultDiv(")
		this.left.printTo(out, indent + 1)
		out.println(",")
		this.right.printTo(out, indent + 1)
		out.println()
		out.print(tabs)
		out.print(")")
	}
}
/**
 * Represents a comparison between boolean values.
 *
 * Corresponds to the `comp` from the CFG.
 */
data class CompareTree(val left: BooleanTree, val right: BooleanTree): BooleanTree {
	override val children: List<Tree?> = listOf(this.left, this.right)

	override fun printTo(out: PrintStream, indent: Int) {
		val tabs = "\t".repeat(indent)
		out.print(tabs)
		out.println("Compare(")
		this.left.printTo(out, indent + 1)
		out.println(",")
		this.right.printTo(out, indent + 1)
		out.println()
		out.print(tabs)
		out.print(")")
	}
}

/**
 * Represents a statement.
 *
 * Corresponds to the `STMT` from the CFG.
 */
sealed interface StatementTree: Tree
/**
 * Represents a `return` statement.
 *
 * Corresponds to the `RETURN` from the CFG.
 */
data class ReturnTree(val value: ExpressionTree): StatementTree {
	override val children: List<Tree?> = listOf(this.value)

	override fun printTo(out: PrintStream, indent: Int) {
		val tabs = "\t".repeat(indent)
		out.print(tabs)
		out.println("Return(")
		this.value.printTo(out, indent + 1)
		out.println()
		out.print(tabs)
		out.print(")")
	}
}
/**
 * Represents a variable declaration.
 *
 * Corresponds to `VDECL`, `ARG`, and `MOREARGS` from the CFG.
 */
data class VariableTree(val rhs: ExpressionTree?): StatementTree {
	override val children: List<Tree?> = listOf(this.rhs)

	override fun printTo(out: PrintStream, indent: Int) {
		val tabs = "\t".repeat(indent)
		out.print(tabs)
		out.println("Variable(")
		this.rhs?.printTo(out, indent + 1) ?: run {
			out.print(tabs)
			out.print("\tnull")
		}
		out.println()
		out.print(tabs)
		out.print(")")
	}
}
/**
 * Represents an assignment to a variable.
 *
 * Corresponds to the `ASSIGN` from the CFG.
 */
data class VariableAssignTree(val rhs: ExpressionTree): StatementTree {
	override val children: List<Tree?> = listOf(this.rhs)

	override fun printTo(out: PrintStream, indent: Int) {
		val tabs = "\t".repeat(indent)
		out.print(tabs)
		out.println("VariableAssign(")
		this.rhs.printTo(out, indent + 1)
		out.println()
		out.print(tabs)
		out.print(")")
	}
}
/**
 * Represents an `if` statement.
 *
 * Corresponds to the `IF` from the CFG.
 */
data class IfTree(val condition: BooleanTree, val block: BlockTree, val elsePart: BlockTree?): StatementTree {
	override val children: List<Tree?> = listOf(this.condition, this.block, this.elsePart)

	override fun printTo(out: PrintStream, indent: Int) {
		val tabs = "\t".repeat(indent)
		out.print(tabs)
		out.println("If(")
		this.condition.printTo(out, indent + 1)
		out.println(",")
		this.block.printTo(out, indent + 1)
		out.println(",")
		this.elsePart?.printTo(out, indent + 1) ?: run {
			out.print(tabs)
			out.print("\tnull")
		}
		out.println()
		out.print(tabs)
		out.print(")")
	}
}
/**
 * Represents an `while` statement.
 *
 * Corresponds to the `WHILE` from the CFG.
 */
data class WhileTree(val condition: BooleanTree, val block: BlockTree): StatementTree {
	override val children: List<Tree?> = listOf(this.condition, this.block)

	override fun printTo(out: PrintStream, indent: Int) {
		val tabs = "\t".repeat(indent)
		out.print(tabs)
		out.println("While(")
		this.condition.printTo(out, indent + 1)
		out.println(",")
		this.block.printTo(out, indent + 1)
		out.println()
		out.print(tabs)
		out.print(")")
	}
}

/**
 * Represents a block of statements.
 *
 * Corresponds to the `BLOCK` from the CFG.
 */
data class BlockTree(val statements: List<StatementTree>): Tree {
	override val children: List<Tree> = this.statements

	override fun printTo(out: PrintStream, indent: Int) {
		val tabs = "\t".repeat(indent)
		out.print(tabs)
		out.print("Block(")
		for(i in this.children.indices) {
			out.println()
			this.children[i].printTo(out, indent + 1)
			if(i != this.children.lastIndex) out.print(",")
		}
		if(this.children.isNotEmpty()) {
			out.println()
			out.print(tabs)
		}
		out.print(")")
	}
}

/**
 * Represents a function declaration.
 *
 * Corresponds to the `FDECL` from the CFG.
 */
data class FunctionTree(val parameters: List<VariableTree>, val body: BlockTree, val returnTree: ReturnTree): Tree {
	override val children: List<Tree?> = this.parameters + this.body + this.returnTree

	override fun printTo(out: PrintStream, indent: Int) {
		val tabs = "\t".repeat(indent)
		out.print(tabs)
		out.println("Function(")
		out.print(tabs)
		out.print("\tparameters=(")
		for(i in this.parameters.indices) {
			out.println()
			this.parameters[i].printTo(out, indent + 2)
			if(i != this.parameters.lastIndex) out.print(",")
		}
		if(this.parameters.isNotEmpty()) {
			out.println()
			out.print(tabs)
			out.print("\t")
		}
		out.println("),")
		this.body.printTo(out, indent + 1)
		out.println(",")
		this.returnTree.printTo(out, indent + 1)
		out.println()
		out.print(tabs)
		out.print(")")
	}
}
/**
 * Represents a class declaration.
 *
 * Corresponds to the `CDECL` from the CFG.
 */
data class ClassTree(val variables: List<VariableTree>, val functions: List<FunctionTree>): Tree {
	override val children: List<Tree> = this.variables + this.functions

	override fun printTo(out: PrintStream, indent: Int) {
		val tabs = "\t".repeat(indent)
		out.print(tabs)
		out.print("Class(")
		for(i in this.children.indices) {
			out.println()
			this.children[i].printTo(out, indent + 1)
			if(i != this.children.lastIndex) out.print(",")
		}
		if(this.children.isNotEmpty()) {
			out.println()
			out.print(tabs)
		}
		out.print(")")
	}
}

/**
 * Represents a whole compilation unit.
 *
 * Corresponds to the `CODE` from the CFG.
 */
data class CodeTree(val variables: List<VariableTree>, val functions: List<FunctionTree>, val classes: List<ClassTree>): Tree {
	override val children: List<Tree> = this.variables + this.functions + this.classes

	override fun printTo(out: PrintStream, indent: Int) {
		for(i in this.children.indices) {
			this.children[i].printTo(out, indent)
			if(i != this.children.lastIndex) out.println(",")
		}
	}
}
