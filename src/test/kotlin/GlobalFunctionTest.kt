/*
 * Copyright 2026 spacedvoid
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.github.spacedvoid.psj

import org.junit.jupiter.api.Test

@Suppress("TestMethodWithoutAssertion")
class GlobalFunctionTest {
	@Test
	fun `simple function without arguments`() {
		testInline("""
			vtype id lparen rparen lbrace
				return literal semi
			rbrace
		""".trimIndent()) {
			nodeOf<FunctionTree> {
				nodeOf<BlockTree> {
					end()
				}
				nodeOf<ReturnTree> {
					nodeOf<LiteralTree> {}
				}
			}
			end()
		}
	}

	@Test
	fun `function returning number`() {
		testInline("""
			vtype id lparen rparen lbrace
				return num semi
			rbrace
		""".trimIndent()
		) {
			nodeOf<FunctionTree> {
				nodeOf<BlockTree> {
					end()
				}
				nodeOf<ReturnTree> {
					nodeOf<NumberTree> {}
				}
			}
			end()
		}
	}

	@Test
	fun `function returning character`() {
		testInline("""
			vtype id lparen rparen lbrace
				return character semi
			rbrace
		""".trimIndent()
		) {
			nodeOf<FunctionTree> {
				nodeOf<BlockTree> {
					end()
				}
				nodeOf<ReturnTree> {
					nodeOf<CharacterTree> {}
				}
			}
			end()
		}
	}

	@Test
	fun `function returning variable`() {
		testInline("""
			vtype id lparen rparen lbrace
				return id semi
			rbrace
		""".trimIndent()
		) {
			nodeOf<FunctionTree> {
				nodeOf<BlockTree> {
					end()
				}
				nodeOf<ReturnTree> {
					nodeOf<IdentifierTree> {}
				}
			}
			end()
		}
	}

	@Test
	fun `function returning numeric operation result`() {
		testInline("""
			vtype id lparen rparen lbrace
				return id addsub id multdiv num semi
			rbrace
		""".trimIndent()
		) {
			nodeOf<FunctionTree> {
				nodeOf<BlockTree> {
					end()
				}
				nodeOf<ReturnTree> {
					nodeOf<AddSubTree> {
						nodeOf<IdentifierTree> {}
						nodeOf<MultDivTree> {
							nodeOf<IdentifierTree> {}
							nodeOf<NumberTree> {}
						}
					}
				}
			}
			end()
		}
		testInline("""
			vtype id lparen rparen lbrace
				return id multdiv lparen num addsub id rparen semi
			rbrace
		""".trimIndent()
		) {
			nodeOf<FunctionTree> {
				nodeOf<BlockTree> {
					end()
				}
				nodeOf<ReturnTree> {
					nodeOf<MultDivTree> {
						nodeOf<IdentifierTree> {}
						nodeOf<AddSubTree> {
							nodeOf<NumberTree> {}
							nodeOf<IdentifierTree> {}
						}
					}
				}
			}
			end()
		}
	}

	@Test
	fun `test function with single argument`() {
		testInline("""
			vtype id lparen vtype id rparen lbrace
				return literal semi
			rbrace
		""".trimIndent()) {
			nodeOf<FunctionTree> {
				nodeOf<VariableTree> {
					nullNode()
				}
				nodeOf<BlockTree> {
					end()
				}
				nodeOf<ReturnTree> {
					nodeOf<LiteralTree> {}
				}
			}
			end()
		}
	}

	@Test
	fun `test function with two arguments`() {
		testInline("""
			vtype id lparen vtype id comma vtype id rparen lbrace
				return literal semi
			rbrace
		""".trimIndent()
		) {
			nodeOf<FunctionTree> {
				nodeOf<VariableTree> {
					nullNode()
				}
				nodeOf<VariableTree> {
					nullNode()
				}
				nodeOf<BlockTree> {
					end()
				}
				nodeOf<ReturnTree> {
					nodeOf<LiteralTree> {}
				}
			}
			end()
		}
	}

	@Test
	fun `test function with three arguments`() {
		testInline(
			"""
			vtype id lparen vtype id comma vtype id comma vtype id rparen lbrace
				return literal semi
			rbrace
		""".trimIndent()
		) {
			nodeOf<FunctionTree> {
				nodeOf<VariableTree> {
					nullNode()
				}
				nodeOf<VariableTree> {
					nullNode()
				}
				nodeOf<VariableTree> {
					nullNode()
				}
				nodeOf<BlockTree> {
					end()
				}
				nodeOf<ReturnTree> {
					nodeOf<LiteralTree> {}
				}
			}
			end()
		}
	}

	@Test
	fun `test function with five arguments`() {
		testInline("""
			vtype id lparen vtype id comma vtype id comma vtype id comma vtype id comma vtype id rparen lbrace
				return literal semi
			rbrace
		""".trimIndent()
		) {
			nodeOf<FunctionTree> {
				repeat(5) {
					nodeOf<VariableTree> {
						nullNode()
					}
				}
				nodeOf<BlockTree> {
					end()
				}
				nodeOf<ReturnTree> {
					nodeOf<LiteralTree> {}
				}
			}
			end()
		}
	}
}
