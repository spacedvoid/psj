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
interface Element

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
	class Code(private val children: List<Element>): NonTerminal
	class Vdecl(private val children: List<Element>): NonTerminal
	class Assign(private val children: List<Element>): NonTerminal
	class RHS(private val children: List<Element>): NonTerminal
	class Expr(private val children: List<Element>): NonTerminal
	class MDExpr(private val children: List<Element>): NonTerminal
	class BExpr(private val children: List<Element>): NonTerminal
	class FDecl(private val children: List<Element>): NonTerminal
	class Arg(private val children: List<Element>): NonTerminal
	class MoreArgs(private val children: List<Element>): NonTerminal
	class Block(private val children: List<Element>): NonTerminal
	class Stmt(private val children: List<Element>): NonTerminal
	class Cond(private val children: List<Element>): NonTerminal
	class MoreComp(private val children: List<Element>): NonTerminal
	class Else(private val children: List<Element>): NonTerminal
	class Return(private val children: List<Element>): NonTerminal
	class Cdecl(private val children: List<Element>): NonTerminal
	class Odecl(private val children: List<Element>): NonTerminal
}
