/*
 * Copyright 2026 spacedvoid
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.github.spacedvoid.psj

fun interface Action {
	operator fun invoke(
		states: ArrayDeque<SlrState>,
		tokenProvider: TokenProvider,
		elements: MutableList<Element>
	): Boolean

	class Terminate(private val abruptly: Boolean = false, private val errorMessage: ((Int) -> String)? = null): Action {
		override fun invoke(states: ArrayDeque<SlrState>, tokenProvider: TokenProvider, elements: MutableList<Element>): Boolean {
			if(this.abruptly) {
				println("Invalid syntax:")
				println()
			}
		}
	}

	class Shift(private val nextState: SlrState): Action {
		override fun invoke(
			states: ArrayDeque<SlrState>,
			tokenProvider: TokenProvider,
			elements: MutableList<Element>
		): Boolean {
			states += this.nextState
			return true
		}
	}

	sealed class Reduce(private val count: Int, private val reduction: (List<Element>) -> NonTerminal): Action {
		override fun invoke(
			states: ArrayDeque<SlrState>,
			tokenProvider: TokenProvider,
			elements: MutableList<Element>
		): Boolean {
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
			states += states.last().goto(nonTerminal)
			return true
		}
	}
}
