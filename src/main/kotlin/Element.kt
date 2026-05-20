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
	val pos: Int
}

/**
 * Represents a single token(terminal): `id`, `num`, `literal`, and so on.
 */
class Token(val type: Type, override val pos: Int): Element {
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
	val children: List<Element>
	override val pos: Int
		get() = this.children.lastOrNull()?.pos ?: -1

	data class Code(override val children: List<Element>): NonTerminal
	data class Vdecl(override val children: List<Element>): NonTerminal
	data class Assign(override val children: List<Element>): NonTerminal
	data class RHS(override val children: List<Element>): NonTerminal
	data class Expr(override val children: List<Element>): NonTerminal
	data class MDExpr(override val children: List<Element>): NonTerminal
	data class BExpr(override val children: List<Element>): NonTerminal
	data class FDecl(override val children: List<Element>): NonTerminal
	data class Arg(override val children: List<Element>): NonTerminal
	data class MoreArgs(override val children: List<Element>): NonTerminal
	data class Block(override val children: List<Element>): NonTerminal
	data class Stmt(override val children: List<Element>): NonTerminal
	data class Cond(override val children: List<Element>): NonTerminal
	data class MoreComp(override val children: List<Element>): NonTerminal
	data class Else(override val children: List<Element>): NonTerminal
	data class Return(override val children: List<Element>): NonTerminal
	data class Cdecl(override val children: List<Element>): NonTerminal
	data class Odecl(override val children: List<Element>): NonTerminal
}
