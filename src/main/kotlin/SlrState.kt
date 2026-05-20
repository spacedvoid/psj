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
	 * Returns the next state to move given the latest [nonTerminal] produced by a reduction.
	 */
	fun goto(nonTerminal: NonTerminal): SlrState? = null

	object State0: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE -> Action.Shift(State5)
			Token.Type.CLASS -> Action.Shift(State6)
			Token.Type.END -> Action.Reduce.Reduce4
			else -> Action.Error
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Code -> State1
			is NonTerminal.Vdecl -> State2
			is NonTerminal.FDecl -> State3
			is NonTerminal.Cdecl -> State4
			else -> null
		}
	}

	object State1: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.END -> Action.Terminate
			else -> Action.Error
		}
	}

	object State2: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE -> Action.Shift(State5)
			Token.Type.CLASS -> Action.Shift(State6)
			Token.Type.END -> Action.Reduce.Reduce4
			else -> Action.Error
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Code -> State7_8_9
			is NonTerminal.Vdecl -> State2
			is NonTerminal.FDecl -> State3
			is NonTerminal.Cdecl -> State4
			else -> null
		}
	}

	object State3: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE -> Action.Shift(State5)
			Token.Type.CLASS -> Action.Shift(State6)
			Token.Type.END -> Action.Reduce.Reduce4
			else -> Action.Error
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Code -> State7_8_9
			is NonTerminal.Vdecl -> State2
			is NonTerminal.FDecl -> State3
			is NonTerminal.Cdecl -> State4
			else -> null
		}
	}

	object State4: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE -> Action.Shift(State5)
			Token.Type.CLASS -> Action.Shift(State6)
			Token.Type.END -> Action.Reduce.Reduce4
			else -> Action.Error
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Code -> State7_8_9
			is NonTerminal.Vdecl -> State2
			is NonTerminal.FDecl -> State3
			is NonTerminal.Cdecl -> State4
			else -> null
		}
	}

	object State5: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.ID -> Action.Shift(State10)
			else -> Action.Error
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Assign -> State11
			else -> null
		}
	}

	object State6: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.ID -> Action.Shift(State12)
			else -> Action.Error
		}
	}

	object State7_8_9: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.END -> Action.Reduce.Reduce1_2_3
			else -> Action.Error
		}
	}

	object State10: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.SEMI -> Action.Shift(State13)
			Token.Type.ASSIGN -> Action.Shift(State15)
			Token.Type.LPAREN -> Action.Shift(State14)
			else -> Action.Error
		}
	}

	object State11: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.SEMI -> Action.Shift(State16)
			else -> Action.Error
		}
	}

	object State12: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.LBRACE -> Action.Shift(State17)
			else -> Action.Error
		}
	}

	typealias State13 = State13_16
	typealias State16 = State13_16
	object State13_16: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE, Token.Type.ID, Token.Type.RBRACE, Token.Type.IF, Token.Type.WHILE, Token.Type.RETURN, Token.Type.CLASS, Token.Type.END ->
				Action.Reduce.Reduce5_6
			else -> Action.Error
		}
	}

	object State14: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE -> Action.Shift(State19)
			Token.Type.RPAREN -> Action.Reduce.Reduce21
			else -> Action.Error
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Arg -> State18
			else -> null
		}
	}

	object State15: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.ID -> Action.Shift(State28)
			Token.Type.LITERAL -> Action.Shift(State22)
			Token.Type.CHARACTER -> Action.Shift(State23)
			Token.Type.BOOLSTR -> Action.Shift(State24)
			Token.Type.LPAREN -> Action.Shift(State27)
			Token.Type.NUM -> Action.Shift(State29)
			else -> Action.Error
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.RHS -> State20
			is NonTerminal.Expr -> State21
			is NonTerminal.MDExpr -> State25
			is NonTerminal.BExpr -> State26
			else -> null
		}
	}

	object State17: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE -> Action.Shift(State5)
			Token.Type.RBRACE -> Action.Reduce.Reduce39
			else -> Action.Error
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Vdecl -> State31
			is NonTerminal.FDecl -> State32
			is NonTerminal.Odecl -> State30
			else -> null
		}
	}

	object State18: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RPAREN -> Action.Shift(State33)
			else -> Action.Error
		}
	}

	object State19: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.ID -> Action.Shift(State34)
			else -> Action.Error
		}
	}

	object State20: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.SEMI -> Action.Reduce.Reduce7
			else -> Action.Error
		}
	}

	typealias State21 = State21_22_23_24
	typealias State22 = State21_22_23_24
	typealias State23 = State21_22_23_24
	typealias State24 = State21_22_23_24
	object State21_22_23_24: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.ASSIGN -> Action.Reduce.Reduce8_9_10_11
			else -> Action.Error
		}
	}

	object State25: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.ASSIGN, Token.Type.RPAREN -> Action.Reduce.Reduce13
			Token.Type.ADDSUB -> Action.Shift(State35)
			else -> Action.Error
		}
	}

	object State26: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.ASSIGN, Token.Type.ADDSUB, Token.Type.RPAREN -> Action.Reduce.Reduce15
			Token.Type.MULTDIV -> Action.Shift(State36)
			else -> Action.Error
		}
	}

	object State27: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.ID -> Action.Shift(State28)
			Token.Type.LPAREN -> Action.Shift(State27)
			Token.Type.NUM -> Action.Shift(State29)
			else -> Action.Error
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
	object State28_29: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.SEMI, Token.Type.ADDSUB, Token.Type.MULTDIV, Token.Type.RPAREN -> Action.Reduce.Reduce17_18
			else -> Action.Error
		}
	}

	object State30: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RBRACE -> Action.Shift(State38)
			else -> Action.Error
		}
	}

	typealias State31 = State31_32
	typealias State32 = State31_32
	object State31_32: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE -> Action.Shift(State5)
			Token.Type.RBRACE -> Action.Reduce.Reduce39
			else -> Action.Error
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Vdecl -> State31
			is NonTerminal.FDecl -> State32
			is NonTerminal.Odecl -> State39_40
			else -> null
		}
	}

	object State33: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.LBRACE -> Action.Shift(State41)
			else -> Action.Error
		}
	}

	object State34: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RPAREN -> Action.Reduce.Reduce23
			Token.Type.COMMA -> Action.Shift(State43)
			else -> Action.Error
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
			else -> Action.Error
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
			else -> Action.Error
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
			else -> Action.Error
		}
	}

	object State38: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE, Token.Type.CLASS, Token.Type.END -> Action.Reduce.Reduce36
			else -> Action.Error
		}
	}

	object State39_40: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RBRACE -> Action.Reduce.Reduce37_38
			else -> Action.Error
		}
	}

	object State41: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE -> Action.Shift(State53)
			Token.Type.ID -> Action.Shift(State54)
			else -> Action.Error
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Vdecl -> State49
			is NonTerminal.Assign -> State50
			is NonTerminal.Block -> State47
			is NonTerminal.Stmt -> State48
			else -> null
		}
	}

	object State42: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RPAREN -> Action.Reduce.Reduce20
			else -> Action.Error
		}
	}

	object State43: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE -> Action.Shift(State55)
			else -> Action.Error
		}
	}

	object State44: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.SEMI, Token.Type.RPAREN -> Action.Reduce.Reduce12
			else -> Action.Error
		}
	}

	object State45: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.SEMI, Token.Type.ADDSUB, Token.Type.RPAREN -> Action.Reduce.Reduce14
			else -> Action.Error
		}
	}

	object State46: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.SEMI, Token.Type.ADDSUB, Token.Type.MULTDIV, Token.Type.RPAREN -> Action.Reduce.Reduce16
			else -> Action.Error
		}
	}

	object State47: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RETURN -> Action.Shift(State57)
			else -> Action.Error
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Return -> State56
			else -> null
		}
	}

	object State48: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE -> Action.Shift(State53)
			Token.Type.ID -> Action.Shift(State54)
			Token.Type.RBRACE, Token.Type.RETURN -> Action.Reduce.Reduce25
			Token.Type.IF -> Action.Shift(State51)
			Token.Type.WHILE -> Action.Shift(State52)
			else -> Action.Error
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Vdecl -> State49
			is NonTerminal.Assign -> State50
			is NonTerminal.Block -> State58
			is NonTerminal.Stmt -> State48
			else -> null
		}
	}

	object State49: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE, Token.Type.ID, Token.Type.RBRACE, Token.Type.IF, Token.Type.WHILE, Token.Type.RETURN ->
				Action.Reduce.Reduce26
			else -> Action.Error
		}
	}

	object State50: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.SEMI -> Action.Shift(State59)
			else -> Action.Error
		}
	}

	object State51: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.LPAREN -> Action.Shift(State60)
			else -> Action.Error
		}
	}

	object State52: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.LPAREN -> Action.Shift(State61)
			else -> Action.Error
		}
	}

	object State53: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.ID -> Action.Shift(State62)
			else -> Action.Error
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Assign -> State11
			else -> null
		}
	}

	object State54: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.ASSIGN -> Action.Shift(State15)
			else -> Action.Error
		}
	}

	object State55: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.ASSIGN -> Action.Shift(State63)
			else -> Action.Error
		}
	}

	object State56: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RBRACE -> Action.Shift(State64)
			else -> Action.Error
		}
	}

	object State57: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.ID -> Action.Shift(State28)
			Token.Type.LITERAL -> Action.Shift(State22)
			Token.Type.CHARACTER -> Action.Shift(State23)
			Token.Type.BOOLSTR -> Action.Shift(State24)
			Token.Type.LPAREN -> Action.Shift(State27)
			Token.Type.NUM -> Action.Shift(State29)
			else -> Action.Error
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.RHS -> State65
			is NonTerminal.Expr -> State21
			is NonTerminal.MDExpr -> State25
			is NonTerminal.BExpr -> State26
			else -> null
		}
	}

	object State58: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RBRACE, Token.Type.RETURN -> Action.Reduce.Reduce24
			else -> Action.Error
		}
	}

	object State59: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE, Token.Type.ID, Token.Type.RBRACE, Token.Type.IF, Token.Type.WHILE, Token.Type.RETURN ->
				Action.Reduce.Reduce27
			else -> Action.Error
		}
	}

	object State60: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.BOOLSTR -> Action.Shift(State67)
			else -> Action.Error
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Cond -> State66
			else -> null
		}
	}

	object State61: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.BOOLSTR -> Action.Shift(State67)
			else -> Action.Error
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Cond -> State68
			else -> null
		}
	}

	object State62: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.SEMI -> Action.Shift(State13)
			Token.Type.ASSIGN -> Action.Shift(State15)
			else -> Action.Error
		}
	}

	object State63: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RPAREN -> Action.Reduce.Reduce23
			Token.Type.COMMA -> Action.Shift(State43)
			else -> Action.Error
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.MoreArgs -> State69
			else -> null
		}
	}

	object State64: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE, Token.Type.RBRACE, Token.Type.CLASS, Token.Type.END -> Action.Reduce.Reduce19
			else -> Action.Error
		}
	}

	object State65: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.SEMI -> Action.Shift(State70)
			else -> Action.Error
		}
	}

	object State66: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RPAREN -> Action.Shift(State71)
			else -> Action.Error
		}
	}

	object State67: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RPAREN -> Action.Reduce.Reduce32
			Token.Type.COMP -> Action.Shift(State73)
			else -> Action.Error
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.MoreComp -> State72
			else -> null
		}
	}

	object State68: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RPAREN -> Action.Shift(State74)
			else -> Action.Error
		}
	}

	object State69: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RPAREN -> Action.Reduce.Reduce22
			else -> Action.Error
		}
	}

	object State70: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RBRACE -> Action.Reduce.Reduce35
			else -> Action.Error
		}
	}

	object State71: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.LBRACE -> Action.Shift(State75)
			else -> Action.Error
		}
	}

	object State72: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RPAREN -> Action.Reduce.Reduce30
			else -> Action.Error
		}
	}

	object State73: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.BOOLSTR -> Action.Shift(State67)
			else -> Action.Error
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Cond -> State76
			else -> null
		}
	}

	object State74: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.LBRACE -> Action.Shift(State77)
			else -> Action.Error
		}
	}

	object State75: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE -> Action.Shift(State53)
			Token.Type.ID -> Action.Shift(State54)
			Token.Type.RBRACE -> Action.Reduce.Reduce25
			Token.Type.IF -> Action.Shift(State51)
			Token.Type.WHILE -> Action.Shift(State52)
			Token.Type.RETURN -> Action.Reduce.Reduce25
			else -> Action.Error
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Vdecl -> State49
			is NonTerminal.Assign -> State50
			is NonTerminal.Block -> State78
			is NonTerminal.Stmt -> State48
			else -> null
		}
	}

	object State76: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RPAREN -> Action.Reduce.Reduce31
			else -> Action.Error
		}
	}

	object State77: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE -> Action.Shift(State53)
			Token.Type.ID -> Action.Shift(State54)
			Token.Type.RBRACE -> Action.Reduce.Reduce25
			Token.Type.IF -> Action.Shift(State51)
			Token.Type.WHILE -> Action.Shift(State52)
			Token.Type.RETURN -> Action.Reduce.Reduce25
			else -> Action.Error
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Vdecl -> State49
			is NonTerminal.Assign -> State50
			is NonTerminal.Block -> State79
			is NonTerminal.Stmt -> State48
			else -> null
		}
	}

	object State78: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RBRACE -> Action.Shift(State80)
			else -> Action.Error
		}
	}

	object State79: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RBRACE -> Action.Shift(State81)
			else -> Action.Error
		}
	}

	object State80: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE, Token.Type.ID, Token.Type.RBRACE, Token.Type.IF, Token.Type.WHILE, Token.Type.RETURN ->
				Action.Reduce.Reduce34
			Token.Type.ELSE -> Action.Shift(State83)
			else -> Action.Error
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Else -> State82
			else -> null
		}
	}

	object State81: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE, Token.Type.ID, Token.Type.RBRACE, Token.Type.IF, Token.Type.WHILE, Token.Type.RETURN ->
				Action.Reduce.Reduce29
			else -> Action.Error
		}
	}

	object State82: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE, Token.Type.ID, Token.Type.RBRACE, Token.Type.IF, Token.Type.WHILE, Token.Type.RETURN ->
				Action.Reduce.Reduce28
			else -> Action.Error
		}
	}

	object State83: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.LBRACE -> Action.Shift(State84)
			else -> Action.Error
		}
	}

	object State84: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE -> Action.Shift(State53)
			Token.Type.ID -> Action.Shift(State54)
			Token.Type.RBRACE -> Action.Reduce.Reduce25
			Token.Type.IF -> Action.Shift(State51)
			Token.Type.WHILE -> Action.Shift(State52)
			Token.Type.RETURN -> Action.Reduce.Reduce25
			else -> Action.Error
		}

		override fun goto(nonTerminal: NonTerminal): SlrState? = when(nonTerminal) {
			is NonTerminal.Vdecl -> State49
			is NonTerminal.Assign -> State50
			is NonTerminal.Block -> State85
			is NonTerminal.Stmt -> State48
			else -> null
		}
	}

	object State85: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.RBRACE -> Action.Shift(State86)
			else -> Action.Error
		}
	}

	object State86: SlrState {
		override fun action(token: Token): Action = when(token.type) {
			Token.Type.VTYPE, Token.Type.ID, Token.Type.RBRACE, Token.Type.IF, Token.Type.WHILE, Token.Type.RETURN ->
				Action.Reduce.Reduce33
			else -> Action.Error
		}
	}
}
