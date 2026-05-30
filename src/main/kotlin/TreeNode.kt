/*
 * Copyright 2026 spacedvoid
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.github.spacedvoid.psj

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
	override val children: List<Tree?> = listOf()
}
/**
 * Represents a literal.
 *
 * Corresponds to the `literal` from the CFG.
 */
object LiteralTree: ExpressionTree {
	override val children: List<Tree?> = listOf()
}
/**
 * Represents a character.
 *
 * Corresponds to the `character` from the CFG.
 */
object CharacterTree: ExpressionTree {
	override val children: List<Tree?> = listOf()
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
}
/**
 * Represents an identifier
 *
 * Corresponds to the `id` from the CFG.
 */
object IdentifierTree: ExpressionTree {
	override val children: List<Tree?> = listOf()
}
/**
 * Represents an addition/subtraction operation.
 *
 * Corresponds to the `addsub` from the CFG.
 */
data class AddSubTree(val left: ExpressionTree, val right: ExpressionTree): ExpressionTree {
	override val children: List<Tree?> = listOf(this.left, this.right)
}
/**
 * Represents a multiplication/division operation.
 *
 * Corresponds to the `multdiv` from the CFG.
 */
data class MultDivTree(val left: ExpressionTree, val right: ExpressionTree): ExpressionTree {
	override val children: List<Tree?> = listOf(this.left, this.right)
}
/**
 * Represents a comparison between boolean values.
 *
 * Corresponds to the `comp` from the CFG.
 */
data class CompareTree(val left: BooleanTree, val right: BooleanTree): BooleanTree {
	override val children: List<Tree?> = listOf(this.left, this.right)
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
}
/**
 * Represents a variable declaration.
 *
 * Corresponds to `VDECL`, `ARG`, and `MOREARGS` from the CFG.
 */
data class VariableTree(val rhs: ExpressionTree?): StatementTree {
	override val children: List<Tree?> = listOf(this.rhs)
}
/**
 * Represents an assignment to a variable.
 *
 * Corresponds to the `ASSIGN` from the CFG.
 */
data class VariableAssignTree(val rhs: ExpressionTree): StatementTree {
	override val children: List<Tree?> = listOf(this.rhs)
}
/**
 * Represents an `if` statement.
 *
 * Corresponds to the `IF` from the CFG.
 */
data class IfTree(val condition: BooleanTree, val block: BlockTree, val elsePart: BlockTree?): StatementTree {
	override val children: List<Tree?> = listOf(this.condition, this.block, this.elsePart)
}
/**
 * Represents an `while` statement.
 *
 * Corresponds to the `WHILE` from the CFG.
 */
data class WhileTree(val condition: BooleanTree, val block: BlockTree): StatementTree {
	override val children: List<Tree?> = listOf(this.condition, this.block)
}

/**
 * Represents a block of statements.
 *
 * Corresponds to the `BLOCK` from the CFG.
 */
data class BlockTree(val statements: List<StatementTree>): Tree {
	override val children: List<Tree?> = this.statements
}

/**
 * Represents a function declaration.
 *
 * Corresponds to the `FDECL` from the CFG.
 */
data class FunctionTree(val parameters: List<VariableTree>, val body: BlockTree, val returnTree: ReturnTree): Tree {
	override val children: List<Tree?> = this.parameters + this.body + this.returnTree
}
/**
 * Represents a class declaration.
 *
 * Corresponds to the `CDECL` from the CFG.
 */
data class ClassTree(val variables: List<VariableTree>, val functions: List<FunctionTree>): Tree {
	override val children: List<Tree?> = this.variables + this.functions
}

/**
 * Represents a whole compilation unit.
 *
 * Corresponds to the `CODE` from the CFG.
 */
data class CodeTree(val variables: List<VariableTree>, val functions: List<FunctionTree>, val classes: List<ClassTree>): Tree {
	override val children: List<Tree?> = this.variables + this.functions + this.classes
}
