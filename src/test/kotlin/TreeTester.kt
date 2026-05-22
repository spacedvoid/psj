/*
 * Copyright 2026 spacedvoid
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.github.spacedvoid.psj

import kotlin.reflect.KClass
import java.io.StringReader

@DslMarker
annotation class TreeTestDsl

/**
 * Class for testing the AST.
 *
 * Each invocation of [Node.nodeOf] and [Node.nullNode] checks the tree's [child][Tree.children] by their order.
 * Use [Node.end] to indicate that no more children trees(including `null`) should be present.
 */
class TreeTester(private val assertions: Node.() -> Unit) {
	@TreeTestDsl
	class Node(private val tree: Tree) {
		private var index = 0

		inline fun <reified T: Tree> nodeOf(noinline assertions: Node.() -> Unit) = nodeOf(T::class, assertions)

		fun nodeOf(klass: KClass<out Tree>, assertions: Node.() -> Unit) {
			if(this.index >= this.tree.children.size)
				throw AssertionError("Index ${this.index} exceeds children count ${this.tree.children.size} of tree ${this.tree}")
			val child = this.tree.children[this.index++]
			if(child == null || !klass.isInstance(child)) throw AssertionError("Tree $child is not an instance of ${klass.qualifiedName}")
			Node(child).assertions()
		}

		fun nullNode() {
			if(this.index >= this.tree.children.size)
				throw AssertionError("Index ${this.index} exceeds children count ${this.tree.children.size} of tree ${this.tree}")
			val child = this.tree.children[this.index++]
			if(child != null) throw AssertionError("${this.index - 1}-th child of tree ${this.tree} is not null")
		}

		fun end() {
			if(this.index != this.tree.children.size)
				throw AssertionError("Index ${this.index} does not match children count ${this.tree.children.size} of tree ${this.tree}")
		}
	}

	fun test(tree: Tree) {
		Node(tree).assertions()
	}
}

fun testInline(code: String, assertions: TreeTester.Node.() -> Unit = {}) {
	TreeTester(assertions).test(StringReader(code).use { parse(it) } ?: throw AssertionError("Parse failed, see above for details"))
}
