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
sealed interface Element

/**
 * Represents a single token(terminal): `id`, `num`, `literal`, and so on.
 */
enum class Token: Element {
	NUM, CHARACTER, BOOLSTR, LITERAL,
	VTYPE, ID, IF, ELSE, WHILE, RETURN,
	CLASS, ADDSUB, MULTDIV, ASSIGN, COMP,
	SEMI, COMMA, LPAREN, RPAREN, LBRACE, RBRACE,
	END;

	override fun toString(): String = this.name.lowercase(Locale.ENGLISH)

	companion object {
		val values: Map<String, Token> = Token.entries.associateBy { it.toString() }
	}
}

/**
 * Represents a non-terminal, each having a list of children elements from a production.
 *
 * For example, a [Vdecl] has `[Token.VTYPE, Token.ID]` as its children.
 */
sealed interface NonTerminal: Element {
	val children: List<Element>

	class Code(override val children: List<Element>): NonTerminal
	class Vdecl(override val children: List<Element>): NonTerminal
	class Assign(override val children: List<Element>): NonTerminal
	class RHS(override val children: List<Element>): NonTerminal
	class Expr(override val children: List<Element>): NonTerminal
	class MDExpr(override val children: List<Element>): NonTerminal
	class BExpr(override val children: List<Element>): NonTerminal
	class FDecl(override val children: List<Element>): NonTerminal
	class Arg(override val children: List<Element>): NonTerminal
	class MoreArgs(override val children: List<Element>): NonTerminal
	class Block(override val children: List<Element>): NonTerminal
	class Stmt(override val children: List<Element>): NonTerminal
	class Cond(override val children: List<Element>): NonTerminal
	class MoreComp(override val children: List<Element>): NonTerminal
	class Else(override val children: List<Element>): NonTerminal
	class Return(override val children: List<Element>): NonTerminal
	class Cdecl(override val children: List<Element>): NonTerminal
	class Odecl(override val children: List<Element>): NonTerminal
}
