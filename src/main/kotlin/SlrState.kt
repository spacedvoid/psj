/*
 * Copyright 2026 spacedvoid
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.github.spacedvoid.psj

/**
 * A state of the parser, namely a row of the SLR table.
 *
 * The N-th state is implemented with a `StateN` object.
 */
interface SlrState {
	/**
	 * Returns an [Action] given the next [token] after the separator.
	 */
	fun action(token: Token): Action
	/**
	 * Returns the next state to move to given the latest [nonTerminal] produced by a reduction.
	 */
	fun goto(nonTerminal: NonTerminal): SlrState? = null

	/*
	 * Each state is commented with a simple description, not as a documentation,
	 * since each state of an SLR parser does not strictly mean a specific situation.
	 * Non-commented states are mostly related to expressions - arithmetic operations, parenthesis, etc.
	 * Error messages for reducing blocks are omitted because we don't know what would come next.
	 */

	// Top-level declaration
	object State0: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE -> Action.Shift(State5)
			Token.Type.CLASS -> Action.Shift(State6)
			Token.Type.END -> Action.Reduce.Reduce4
			else -> Action.Error("Expected a declaration")
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Code -> State1
			is NonTerminal.Vdecl, is NonTerminal.FDecl, is NonTerminal.Cdecl -> State2_3_4
			else -> null
		}
	}

	// End of code
	object State1: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.END -> Action.Terminate
			else -> Action.Error()
		}
	}

	// More top-level declarations
	object State2_3_4: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE -> Action.Shift(State5)
			Token.Type.CLASS -> Action.Shift(State6)
			Token.Type.END -> Action.Reduce.Reduce4
			else -> Action.Error("Expected a declaration")
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Code -> State7_8_9
			is NonTerminal.Vdecl, is NonTerminal.FDecl, is NonTerminal.Cdecl -> State2_3_4
			else -> null
		}
	}

	// Variable or function identifier
	object State5: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.ID -> Action.Shift(State10)
			else -> Action.Error("Expected an identifier")
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Assign -> State11
			else -> null
		}
	}

	// Class identifier
	object State6: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.ID -> Action.Shift(State12)
			else -> Action.Error("Expected an identifier")
		}
	}

	// End of top-level declaration
	object State7_8_9: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.END -> Action.Reduce.Reduce1_2_3
			else -> Action.Error()
		}
	}

	// Variable or function definition
	object State10: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.SEMI -> Action.Shift(State13)
			Token.Type.ASSIGN -> Action.Shift(State15)
			Token.Type.LPAREN -> Action.Shift(State14)
			else -> Action.Error("Expected an expression or ';'")
		}
	}

	// End of variable definition
	object State11: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.SEMI -> Action.Shift(State16)
			else -> Action.Error("Expected ';'")
		}
	}

	// Class opening brace
	object State12: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.LBRACE -> Action.Shift(State17)
			else -> Action.Error("Expected '{'")
		}
	}

	typealias State13 = State13_16
	typealias State16 = State13_16
	// End of variable declaration
	object State13_16: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE, Token.Type.ID, Token.Type.RBRACE, Token.Type.IF, Token.Type.WHILE, Token.Type.RETURN, Token.Type.CLASS, Token.Type.END ->
				Action.Reduce.Reduce5_6
			else -> Action.Error()
		}
	}

	// Function parameters list
	object State14: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE -> Action.Shift(State19)
			Token.Type.RPAREN -> Action.Reduce.Reduce21
			else -> Action.Error("Expected a parameter declaration or ')'")
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Arg -> State18
			else -> null
		}
	}

	// Expression
	object State15: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.ID -> Action.Shift(State28)
			Token.Type.LITERAL -> Action.Shift(State22)
			Token.Type.CHARACTER -> Action.Shift(State23)
			Token.Type.BOOLSTR -> Action.Shift(State24)
			Token.Type.LPAREN -> Action.Shift(State27)
			Token.Type.NUM -> Action.Shift(State29)
			else -> Action.Error("Expected an expression")
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.RHS -> State20
			is NonTerminal.Expr -> State21
			is NonTerminal.MDExpr -> State25
			is NonTerminal.BExpr -> State26
			else -> null
		}
	}

	// Class body
	object State17: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE -> Action.Shift(State5)
			Token.Type.RBRACE -> Action.Reduce.Reduce38
			else -> Action.Error("Expected a variable or function declaration, or '}'")
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Vdecl -> State31
			is NonTerminal.FDecl -> State32
			is NonTerminal.Odecl -> State30
			else -> null
		}
	}

	// End of function parameter declarations
	object State18: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RPAREN -> Action.Shift(State33)
			else -> Action.Error("Expected ')'")
		}
	}

	// Function parameter declaration
	object State19: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.ID -> Action.Shift(State34)
			else -> Action.Error("Expected an identifier")
		}
	}

	// End of expression
	object State20: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.SEMI -> Action.Reduce.Reduce7
			else -> Action.Error("Expected ';'")
		}
	}

	typealias State21 = State21_22_23_24
	typealias State22 = State21_22_23_24
	typealias State23 = State21_22_23_24
	typealias State24 = State21_22_23_24
	// Non-numeric expressions
	object State21_22_23_24: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.SEMI -> Action.Reduce.Reduce8_9_10_11
			else -> Action.Error("Expected ';'")
		}
	}

	object State25: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.SEMI, Token.Type.RPAREN -> Action.Reduce.Reduce13
			Token.Type.ADDSUB -> Action.Shift(State35)
			else -> Action.Error()
		}
	}

	object State26: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.SEMI, Token.Type.ADDSUB, Token.Type.RPAREN -> Action.Reduce.Reduce15
			Token.Type.MULTDIV -> Action.Shift(State36)
			else -> Action.Error()
		}
	}

	// Parenthesized expression
	object State27: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.ID -> Action.Shift(State28)
			Token.Type.LPAREN -> Action.Shift(State27)
			Token.Type.NUM -> Action.Shift(State29)
			else -> Action.Error("Expected an expression")
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Expr -> State37
			is NonTerminal.MDExpr -> State25
			is NonTerminal.BExpr -> State26
			else -> null
		}
	}

	typealias State28 = State28_29
	typealias State29 = State28_29
	// Numeric expressions(identifiers, number literals)
	object State28_29: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.SEMI, Token.Type.ADDSUB, Token.Type.MULTDIV, Token.Type.RPAREN -> Action.Reduce.Reduce17_18
			else -> Action.Error()
		}
	}

	// End of class declaration
	object State30: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RBRACE -> Action.Shift(State38)
			else -> Action.Error("Expected '}'")
		}
	}

	typealias State31 = State31_32
	typealias State32 = State31_32
	// Variable or function declaration in class
	object State31_32: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE -> Action.Shift(State5)
			Token.Type.RBRACE -> Action.Reduce.Reduce38
			else -> Action.Error()
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Vdecl -> State31
			is NonTerminal.FDecl -> State32
			is NonTerminal.Odecl -> State39_40
			else -> null
		}
	}

	// Function opening brace
	object State33: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.LBRACE -> Action.Shift(State41)
			else -> Action.Error("Expected '{'")
		}
	}

	// End of function parameter
	object State34: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RPAREN -> Action.Reduce.Reduce23
			Token.Type.COMMA -> Action.Shift(State43)
			else -> Action.Error("Expected ',' or ')'")
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.MoreArgs -> State42
			else -> null
		}
	}

	object State35: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.ID -> Action.Shift(State28)
			Token.Type.LPAREN -> Action.Shift(State27)
			Token.Type.NUM -> Action.Shift(State29)
			else -> Action.Error()
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Expr -> State44
			is NonTerminal.MDExpr -> State25
			is NonTerminal.BExpr -> State26
			else -> null
		}
	}

	object State36: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.ID -> Action.Shift(State28)
			Token.Type.LPAREN -> Action.Shift(State27)
			Token.Type.NUM -> Action.Shift(State29)
			else -> Action.Error()
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.MDExpr -> State45
			is NonTerminal.BExpr -> State26
			else -> null
		}
	}

	object State37: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RPAREN -> Action.Shift(State46)
			else -> Action.Error()
		}
	}

	// More top-level declarations
	object State38: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE, Token.Type.CLASS, Token.Type.END -> Action.Reduce.Reduce35
			else -> Action.Error("Expected a declaration")
		}
	}

	// End of class definition
	object State39_40: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RBRACE -> Action.Reduce.Reduce36_37
			else -> Action.Error("Expected '}'")
		}
	}

	// Block body
	object State41: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE -> Action.Shift(State53)
			Token.Type.ID -> Action.Shift(State54)
			Token.Type.RBRACE, Token.Type.RETURN -> Action.Reduce.Reduce25
			Token.Type.IF -> Action.Shift(State51)
			Token.Type.WHILE -> Action.Shift(State52)
			else -> Action.Error()
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Vdecl -> State49
			is NonTerminal.Assign -> State50
			is NonTerminal.Block -> State47
			is NonTerminal.Stmt -> State48
			else -> null
		}
	}

	// End of function parameters
	object State42: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RPAREN -> Action.Reduce.Reduce20
			else -> Action.Error("Expected ')'")
		}
	}

	// More function parameters
	object State43: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE -> Action.Shift(State55)
			else -> Action.Error("Expected a parameter declaration")
		}
	}

	object State44: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.SEMI, Token.Type.RPAREN -> Action.Reduce.Reduce12
			else -> Action.Error()
		}
	}

	object State45: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.SEMI, Token.Type.ADDSUB, Token.Type.RPAREN -> Action.Reduce.Reduce14
			else -> Action.Error()
		}
	}

	object State46: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.SEMI, Token.Type.ADDSUB, Token.Type.MULTDIV, Token.Type.RPAREN -> Action.Reduce.Reduce16
			else -> Action.Error()
		}
	}

	// Return statement(last statement of function body)
	object State47: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RETURN -> Action.Shift(State57)
			else -> Action.Error("Expected 'return'")
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Return -> State56
			else -> null
		}
	}

	// More statements
	object State48: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE -> Action.Shift(State53)
			Token.Type.ID -> Action.Shift(State54)
			Token.Type.RBRACE, Token.Type.RETURN -> Action.Reduce.Reduce25
			Token.Type.IF -> Action.Shift(State51)
			Token.Type.WHILE -> Action.Shift(State52)
			else -> Action.Error()
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Vdecl -> State49
			is NonTerminal.Assign -> State50
			is NonTerminal.Block -> State58
			is NonTerminal.Stmt -> State48
			else -> null
		}
	}

	// End of local variable declaration
	object State49: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE, Token.Type.ID, Token.Type.RBRACE, Token.Type.IF, Token.Type.WHILE, Token.Type.RETURN ->
				Action.Reduce.Reduce26
			else -> Action.Error()
		}
	}

	// End of assignment
	object State50: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.SEMI -> Action.Shift(State59)
			else -> Action.Error("Expected ';'")
		}
	}

	// If statement
	object State51: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.LPAREN -> Action.Shift(State60)
			else -> Action.Error("Expected '('")
		}
	}

	// While statement
	object State52: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.LPAREN -> Action.Shift(State61)
			else -> Action.Error("Expected '('")
		}
	}

	// Variable declaration in function
	object State53: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.ID -> Action.Shift(State62)
			else -> Action.Error("Expected an identifier")
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Assign -> State11
			else -> null
		}
	}

	// Variable assignment
	object State54: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.ASSIGN -> Action.Shift(State15)
			else -> Action.Error("Expected '='")
		}
	}

	// More function parameter declarations
	object State55: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.ID -> Action.Shift(State63)
			else -> Action.Error("Expected an identifier")
		}
	}

	// End of function body
	object State56: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RBRACE -> Action.Shift(State64)
			else -> Action.Error("Expected '}'")
		}
	}

	// Return statement's value
	object State57: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.ID -> Action.Shift(State28)
			Token.Type.LITERAL -> Action.Shift(State22)
			Token.Type.CHARACTER -> Action.Shift(State23)
			Token.Type.BOOLSTR -> Action.Shift(State24)
			Token.Type.LPAREN -> Action.Shift(State27)
			Token.Type.NUM -> Action.Shift(State29)
			else -> Action.Error("Expected an expression")
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.RHS -> State65
			is NonTerminal.Expr -> State21
			is NonTerminal.MDExpr -> State25
			is NonTerminal.BExpr -> State26
			else -> null
		}
	}

	// End of if/else/while/function block
	object State58: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RBRACE, Token.Type.RETURN -> Action.Reduce.Reduce24
			else -> Action.Error()
		}
	}

	// End of assignment statement
	object State59: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE, Token.Type.ID, Token.Type.RBRACE, Token.Type.IF, Token.Type.WHILE, Token.Type.RETURN ->
				Action.Reduce.Reduce27
			else -> Action.Error()
		}
	}

	// If statement condition
	object State60: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.BOOLSTR -> Action.Shift(State67)
			else -> Action.Error("Expected a boolean")
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Cond -> State66
			else -> null
		}
	}

	// While statement condition
	object State61: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.BOOLSTR -> Action.Shift(State67)
			else -> Action.Error("Expected a boolean")
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Cond -> State68
			else -> null
		}
	}

	// Variable definition in function
	object State62: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.SEMI -> Action.Shift(State13)
			Token.Type.ASSIGN -> Action.Shift(State15)
			else -> Action.Error("Expected '=' or ';'")
		}
	}

	// End of more function parameters
	object State63: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RPAREN -> Action.Reduce.Reduce23
			Token.Type.COMMA -> Action.Shift(State43)
			else -> Action.Error("Expected ',' or ')'")
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.MoreArgs -> State69
			else -> null
		}
	}

	// End of function declaration
	object State64: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE, Token.Type.RBRACE, Token.Type.CLASS, Token.Type.END -> Action.Reduce.Reduce19
			else -> Action.Error("Expected a declaration or ';'")
		}
	}

	// End of return statement's value
	object State65: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.SEMI -> Action.Shift(State70)
			else -> Action.Error("Expected ';'")
		}
	}

	// End of if condition
	object State66: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RPAREN -> Action.Shift(State71)
			else -> Action.Error("Expected ')'")
		}
	}

	// If/while statement condition
	object State67: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RPAREN -> Action.Reduce.Reduce30
			Token.Type.COMP -> Action.Shift(State72)
			else -> Action.Error("Expected an operator or ')'")
		}
	}

	// End of while statement condition
	object State68: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RPAREN -> Action.Shift(State73)
			else -> Action.Error("Expected ')'")
		}
	}

	// End of function parameters
	object State69: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RPAREN -> Action.Reduce.Reduce22
			else -> Action.Error("Expected ')'")
		}
	}

	// End of return statement
	object State70: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RBRACE -> Action.Reduce.Reduce34
			else -> Action.Error("Expected '}'")
		}
	}

	// Start of if statement body
	object State71: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.LBRACE -> Action.Shift(State74)
			else -> Action.Error("Expected '{'")
		}
	}

	// More conditions in if/while statement
	object State72: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.BOOLSTR -> Action.Shift(State67)
			else -> Action.Error("Expected a boolean")
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Cond -> State75
			else -> null
		}
	}

	// Start of while statement body
	object State73: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.LBRACE -> Action.Shift(State76)
			else -> Action.Error("Expected '{'")
		}
	}

	// If statement body
	// Don't understand why return statements are also handled here, instead of immediately aborting...
	object State74: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE -> Action.Shift(State53)
			Token.Type.ID -> Action.Shift(State54)
			Token.Type.RBRACE -> Action.Reduce.Reduce25
			Token.Type.IF -> Action.Shift(State51)
			Token.Type.WHILE -> Action.Shift(State52)
			Token.Type.RETURN -> Action.Reduce.Reduce25
			else -> Action.Error("Expected a statement or '}'")
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Vdecl -> State49
			is NonTerminal.Assign -> State50
			is NonTerminal.Block -> State77
			is NonTerminal.Stmt -> State48
			else -> null
		}
	}

	// End of conditions in if/while
	object State75: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RPAREN -> Action.Reduce.Reduce31
			else -> Action.Error("Expected ')'")
		}
	}

	// While statement body
	object State76: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE -> Action.Shift(State53)
			Token.Type.ID -> Action.Shift(State54)
			Token.Type.RBRACE -> Action.Reduce.Reduce25
			Token.Type.IF -> Action.Shift(State51)
			Token.Type.WHILE -> Action.Shift(State52)
			Token.Type.RETURN -> Action.Reduce.Reduce25
			else -> Action.Error("Expected a statement or '}'")
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Vdecl -> State49
			is NonTerminal.Assign -> State50
			is NonTerminal.Block -> State78
			is NonTerminal.Stmt -> State48
			else -> null
		}
	}

	// End of if statement body
	object State77: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RBRACE -> Action.Shift(State79)
			else -> Action.Error("Expected '}'")
		}
	}

	// End of while statement body
	object State78: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RBRACE -> Action.Shift(State80)
			else -> Action.Error("Expected '}'")
		}
	}

	// Optional else statement
	object State79: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE, Token.Type.ID, Token.Type.RBRACE, Token.Type.IF, Token.Type.WHILE, Token.Type.RETURN ->
				Action.Reduce.Reduce33
			Token.Type.ELSE -> Action.Shift(State82)
			else -> Action.Error()
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Else -> State81
			else -> null
		}
	}

	// End of while statement
	object State80: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE, Token.Type.ID, Token.Type.RBRACE, Token.Type.IF, Token.Type.WHILE, Token.Type.RETURN ->
				Action.Reduce.Reduce29
			else -> Action.Error()
		}
	}

	// End of else
	object State81: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE, Token.Type.ID, Token.Type.RBRACE, Token.Type.IF, Token.Type.WHILE, Token.Type.RETURN ->
				Action.Reduce.Reduce28
			else -> Action.Error()
		}
	}

	// Else block
	object State82: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.LBRACE -> Action.Shift(State83)
			else -> Action.Error("Expected '{'")
		}
	}

	// Else body
	object State83: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE -> Action.Shift(State53)
			Token.Type.ID -> Action.Shift(State54)
			Token.Type.RBRACE -> Action.Reduce.Reduce25
			Token.Type.IF -> Action.Shift(State51)
			Token.Type.WHILE -> Action.Shift(State52)
			Token.Type.RETURN -> Action.Reduce.Reduce25
			else -> Action.Error("Expected a statement or '}'")
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Vdecl -> State49
			is NonTerminal.Assign -> State50
			is NonTerminal.Block -> State84
			is NonTerminal.Stmt -> State48
			else -> null
		}
	}

	// End of else block
	object State84: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RBRACE -> Action.Shift(State85)
			else -> Action.Error("Expected '}'")
		}
	}

	// End of else
	object State85: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE, Token.Type.ID, Token.Type.RBRACE, Token.Type.IF, Token.Type.WHILE, Token.Type.RETURN ->
				Action.Reduce.Reduce32
			else -> Action.Error()
		}
	}
}
