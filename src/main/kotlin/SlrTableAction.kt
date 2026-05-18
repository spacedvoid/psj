/*
 * Copyright 2026 spacedvoid
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.github.spacedvoid.psj

/**
 * The result after consuming a token from the source.
 */
enum class TokenAcceptResult {
	CONTINUE, ACCEPT, REJECT
}

/**
 * A strategy object that can be returned from [SlrState.action].
 */
fun interface Action {
	operator fun invoke(
		states: ArrayDeque<SlrState>,
		tokenProvider: TokenProvider,
		elements: MutableList<Element>
	): TokenAcceptResult

	/**
	 * Terminates the parsing by accepting it.
	 */
	object Terminate: Action {
		override fun invoke(states: ArrayDeque<SlrState>, tokenProvider: TokenProvider, elements: MutableList<Element>): TokenAcceptResult =
			TokenAcceptResult.ACCEPT
	}

	/**
	 * Terminates the parsing by rejecting it.
	 */
	object Error: Action {
		override fun invoke(states: ArrayDeque<SlrState>, tokenProvider: TokenProvider, elements: MutableList<Element>): TokenAcceptResult {
			println("Unexpected token ${elements.last()} at line ${tokenProvider.lineNumber}")
			return TokenAcceptResult.REJECT
		}
	}

	/**
	 * A shift action to the [nextState].
	 */
	class Shift(private val nextState: SlrState): Action {
		override fun invoke(
			states: ArrayDeque<SlrState>,
			tokenProvider: TokenProvider,
			elements: MutableList<Element>
		): TokenAcceptResult {
			states += this.nextState
			elements += tokenProvider.next
			tokenProvider.shift()
			return TokenAcceptResult.CONTINUE
		}
	}

	/**
	 * A reduction.
	 *
	 * The implementation simply removes [count] elements from the left substring
	 * and cumulates them into the corresponding [NonTerminal].
	 * The exact production to use is implemented with `ReduceN` objects.
	 */
	sealed class Reduce(private val count: Int, private val reduction: (List<Element>) -> NonTerminal): Action {
		override fun invoke(
			states: ArrayDeque<SlrState>,
			tokenProvider: TokenProvider,
			elements: MutableList<Element>
		): TokenAcceptResult {
			if(states.size < this.count) throw AssertionError(
				"Cannot remove ${this.count} states from ${states.size} states:\nStates: $states\nElements: $elements"
			)
			if(elements.size < this.count) throw AssertionError(
				"Cannot remove ${this.count} elements from ${elements.size} elements:\nStates: $states\nElements: $elements"
			)
			val elementsToRemove = elements.subList(elements.size - this.count, elements.size)
			val nonTerminal = this.reduction(elementsToRemove)
			elementsToRemove.clear()
			states.subList(states.size - this.count, states.size).clear()
			val nextState = states.last().goto(nonTerminal)
			if(nextState == null) {
				fun Element.findFirstTerminal(): Token? = when(this) {
					is Token -> this
					is NonTerminal -> this.children.firstNotNullOfOrNull { it.findFirstTerminal() }
				}

				val lastToken = elements.asReversed().firstNotNullOfOrNull { it.findFirstTerminal() }
				if(lastToken != null) println("Unexpected token $lastToken at line ${tokenProvider.lineNumber}")
				else println("Unknown goto for non-terminal $nonTerminal on state ${states.last()}")
				return TokenAcceptResult.REJECT
			}
			states += nextState
			return TokenAcceptResult.CONTINUE
		}

		/**
		 * `CODE     -> VDECL CODE`,
		 * `CODE     -> FDECL CODE`,
		 * `CODE     -> CDECL CODE`
		 */
		object Reduce1_2_3: Reduce(2, NonTerminal::Code)

		/** `CODE     -> ''` */
		object Reduce4: Reduce(0, { NonTerminal.Code(listOf()) })

		/**
		 * VDECL    -> vtype id semi`,
		 * `VDECL    -> vtype ASSIGN semi`
		 */
		object Reduce5_6: Reduce(3, NonTerminal::Vdecl)

		/** `ASSIGN   -> id assign RHS` */
		object Reduce7: Reduce(3, NonTerminal::Assign)

		/**
		 * `RHS      -> EXPR`,
		 * `RHS      -> literal`,
		 * `RHS      -> character`,
		 * `RHS      -> boolstr`
		 */
		object Reduce8_9_10_11: Reduce(1, NonTerminal::RHS)

		/** `EXPR     -> MDEXPR addsub EXPR` */
		object Reduce12: Reduce(3, NonTerminal::Expr)

		/** `EXPR     -> MDEXPR` */
		object Reduce13: Reduce(1, NonTerminal::Expr)

		/** `MDEXPR   -> BEXPR multdiv MDEXPR` */
		object Reduce14: Reduce(3, NonTerminal::MDExpr)

		/** `MDEXPR   -> BEXPR` */
		object Reduce15: Reduce(1, NonTerminal::MDExpr)

		/** `BEXPR    -> lparen EXPR rparen` */
		object Reduce16: Reduce(3, NonTerminal::BExpr)

		/**
		 * `BEXPR    -> id`,
		 * `BEXPR    -> num`
		 */
		object Reduce17_18: Reduce(1, NonTerminal::BExpr)

		/** `FDECL    -> vtype id lparen ARG rparen lbrace BLOCK RETURN rbrace` */
		object Reduce19: Reduce(9, NonTerminal::FDecl)

		/** `ARG      -> vtype id MOREARGS` */
		object Reduce20: Reduce(3, NonTerminal::Arg)

		/** `ARG      -> ''` */
		object Reduce21: Reduce(0, { NonTerminal.Arg(listOf()) })

		/** `MOREARGS -> comma vtype id MOREARGS` */
		object Reduce22: Reduce(4, NonTerminal::MoreArgs)

		/** `MOREARGS -> ''` */
		object Reduce23: Reduce(0, { NonTerminal.MoreArgs(listOf()) })

		/** `BLOCK    -> STMT BLOCK` */
		object Reduce24: Reduce(2, NonTerminal::Block)

		/** `BLOCK    -> ''` */
		object Reduce25: Reduce(0, { NonTerminal.Block(listOf()) })

		/** `STMT     -> VDECL` */
		object Reduce26: Reduce(1, NonTerminal::Stmt)

		/** `STMT     -> ASSIGN semi` */
		object Reduce27: Reduce(2, NonTerminal::Stmt)

		/** `STMT     -> if lparen COND rparen lbrace BLOCK rbrace ELSE` */
		object Reduce28: Reduce(8, NonTerminal::Stmt)
		/** `STMT     -> while lparen COND rparen lbrace BLOCK rbrace` */
		object Reduce29: Reduce(7, NonTerminal::Stmt)

		/** `COND     -> boolstr MORECOMP` */
		object Reduce30: Reduce(2, NonTerminal::Cond)

		/** `MORECOMP -> comp COND` */
		object Reduce31: Reduce(2, NonTerminal::MoreComp)

		/** `MORECOMP -> ''` */
		object Reduce32: Reduce(0, { NonTerminal.MoreComp(listOf()) })

		/** `ELSE     -> else lbrace BLOCK rbrace` */
		object Reduce33: Reduce(4, NonTerminal::Else)

		/** `ELSE     -> ''` */
		object Reduce34: Reduce(0, { NonTerminal.Else(listOf()) })

		/** `RETURN   -> return RHS semi` */
		object Reduce35: Reduce(3, NonTerminal::Return)

		/** `CDECL    -> class id lbrace ODECL rbrace` */
		object Reduce36: Reduce(5, NonTerminal::Cdecl)

		/**
		 * `ODECL    -> VDECL ODECL`,
		 * `ODECL    -> FDECL ODECL`
		 */
		object Reduce37_38: Reduce(2, NonTerminal::Odecl)

		/** `ODECL    -> ''` */
		object Reduce39: Reduce(0, { NonTerminal.Odecl(listOf()) })
	}
}
