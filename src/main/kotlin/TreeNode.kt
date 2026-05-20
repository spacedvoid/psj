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
 * and it is omitted from the [ConditionTree].
 */
sealed interface Tree

/**
 * Represents an expression.
 *
 * Corresponds to `RHS` and `EXPR` from the CFG.
 */
interface ExpressionTree: Tree
/**
 * Represents a number.
 *
 * Corresponds to the `num` from the CFG.
 */
object NumberTree: ExpressionTree
/**
 * Represents a literal.
 *
 * Corresponds to the `literal` from the CFG.
 */
object LiteralTree: ExpressionTree
/**
 * Represents a character.
 *
 * Corresponds to the `character` from the CFG.
 */
object CharacterTree: ExpressionTree
/**
 * Represents a boolean-valued expression.
 *
 * Corresponds to `boolstr` or `COND` from the CFG.
 */
interface BooleanTree: ExpressionTree
/**
 * Represents a boolean value.
 *
 * Corresponds to the `boolstr` from the CFG.
 */
object BooleanLiteralTree: BooleanTree
/**
 * Represents an identifier
 *
 * Corresponds to the `id` from the CFG.
 */
object IdentifierTree: ExpressionTree
/**
 * Represents an addition/subtraction operation.
 *
 * Corresponds to the `addsub` from the CFG.
 */
data class AddSubTree(val left: ExpressionTree, val right: ExpressionTree): ExpressionTree
/**
 * Represents a multiplication/division operation.
 *
 * Corresponds to the `multdiv` from the CFG.
 */
data class MultDivTree(val left: ExpressionTree, val right: ExpressionTree): ExpressionTree
/**
 * Represents a comparison between boolean values.
 *
 * Corresponds to the `COND` from the CFG.
 */
data class ConditionTree(val booleans: List<BooleanTree>): BooleanTree

/**
 * Represents a statement.
 *
 * Corresponds to the `STMT` from the CFG.
 */
interface StatementTree: Tree
/**
 * Represents a `return` statement.
 *
 * Corresponds to the `RETURN` from the CFG.
 */
data class ReturnTree(val value: ExpressionTree): StatementTree
/**
 * Represents a variable declaration.
 *
 * Corresponds to `VDECL`, `ARG`, and `MOREARGS` from the CFG.
 */
data class VariableTree(val rhs: ExpressionTree?): StatementTree
/**
 * Represents an assignment to a variable.
 *
 * Corresponds to the `ASSIGN` from the CFG.
 */
data class VariableAssignTree(val rhs: ExpressionTree): StatementTree
/**
 * Represents an `if` statement.
 *
 * Corresponds to the `IF` from the CFG.
 */
data class IfTree(val condition: BooleanTree, val block: BlockTree, val elsePart: BlockTree?): StatementTree
/**
 * Represents an `while` statement.
 *
 * Corresponds to the `WHILE` from the CFG.
 */
data class WhileTree(val condition: BooleanTree, val block: BlockTree): StatementTree

/**
 * Represents a block of statements.
 *
 * Corresponds to the `BLOCK` from the CFG.
 */
data class BlockTree(val statements: List<StatementTree>): Tree

/**
 * Represents a function declaration.
 *
 * Corresponds to the `FDECL` from the CFG.
 */
data class FunctionTree(val parameters: List<VariableTree>, val body: BlockTree, val returnTree: ReturnTree): Tree
/**
 * Represents a class declaration.
 *
 * Corresponds to the `CDECL` from the CFG.
 */
data class ClassTree(val variables: List<VariableTree>, val functions: List<FunctionTree>): Tree

/**
 * Represents a whole compilation unit.
 *
 * Corresponds to the `CODE` from the CFG.
 */
data class CodeTree(val variables: List<VariableTree>, val functions: List<FunctionTree>, val classes: List<ClassTree>): Tree
