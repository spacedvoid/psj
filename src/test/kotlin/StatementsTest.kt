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
class StatementsTest {
	@Test
	fun `if-statement with simple boolean condition`() {
		testInline("""
			vtype id lparen rparen lbrace
				if lparen boolstr rparen lbrace
					vtype id semi
				rbrace
				return id semi
			rbrace
		""".trimIndent()) {
			nodeOf<FunctionTree> {
				nodeOf<BlockTree> {
					nodeOf<IfTree> {
						nodeOf<ConditionTree> {
							nodeOf<BooleanLiteralTree> {}
							end()
						}
						nodeOf<BlockTree> {
							nodeOf<VariableTree> {
								nullNode()
							}
						}
						nullNode()
					}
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
	fun `if-statement with two booleans`() {
		testInline(
			"""
			vtype id lparen rparen lbrace
				if lparen boolstr comp boolstr rparen lbrace
					vtype id semi
				rbrace
				return num semi
			rbrace
		""".trimIndent()
		) {
			nodeOf<FunctionTree> {
				nodeOf<BlockTree> {
					nodeOf<IfTree> {
						nodeOf<ConditionTree> {
							nodeOf<BooleanLiteralTree> {}
							nodeOf<BooleanLiteralTree> {}
							end()
						}
						nodeOf<BlockTree> {
							nodeOf<VariableTree> {
								nullNode()
							}
						}
						nullNode()
					}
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
	fun `if-statement with three booleans`() {
		testInline(
			"""
			vtype id lparen rparen lbrace
				if lparen boolstr comp boolstr comp boolstr rparen lbrace
					vtype id semi
				rbrace
				return literal semi
			rbrace
		""".trimIndent()
		) {
			nodeOf<FunctionTree> {
				nodeOf<BlockTree> {
					nodeOf<IfTree> {
						nodeOf<ConditionTree> {
							nodeOf<BooleanLiteralTree> {}
							nodeOf<BooleanLiteralTree> {}
							nodeOf<BooleanLiteralTree> {}
							end()
						}
						nodeOf<BlockTree> {
							nodeOf<VariableTree> {
								nullNode()
							}
						}
						nullNode()
					}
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
	fun `if-statement with five booleans`() {
		testInline(
			"""
			vtype id lparen rparen lbrace
				if lparen boolstr comp boolstr comp boolstr comp boolstr comp boolstr rparen lbrace
					vtype id semi
				rbrace
				return character semi
			rbrace
		""".trimIndent()
		) {
			nodeOf<FunctionTree> {
				nodeOf<BlockTree> {
					nodeOf<IfTree> {
						nodeOf<ConditionTree> {
							repeat(5) {
								nodeOf<BooleanLiteralTree> {}
							}
							end()
						}
						nodeOf<BlockTree> {
							nodeOf<VariableTree> {
								nullNode()
							}
						}
						nullNode()
					}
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
	fun `if-else statement`() {
		testInline(
			"""
			vtype id lparen rparen lbrace
				if lparen boolstr rparen lbrace
					vtype id semi
				rbrace
				else lbrace
					vtype id assign num semi
				rbrace
				return id semi
			rbrace
		""".trimIndent()
		) {
			nodeOf<FunctionTree> {
				nodeOf<BlockTree> {
					nodeOf<IfTree> {
						nodeOf<ConditionTree> {
							nodeOf<BooleanLiteralTree> {}
							end()
						}
						nodeOf<BlockTree> {
							nodeOf<VariableTree> {
								nullNode()
							}
						}
						nodeOf<BlockTree> {
							nodeOf<VariableTree> {
								nodeOf<NumberTree> {}
							}
						}
					}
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
	fun `nested if-else`() {
		testInline(
			"""
			vtype id lparen rparen lbrace
				if lparen boolstr rparen lbrace
					if lparen boolstr rparen lbrace
						vtype id semi
					rbrace
					else lbrace
						vtype id assign id semi
					rbrace
				rbrace
				else lbrace
					if lparen boolstr rparen lbrace
						vtype id assign num semi
					rbrace
					else lbrace
						vtype id semi
					rbrace
				rbrace
				return id semi
			rbrace
		""".trimIndent()
		) {
			nodeOf<FunctionTree> {
				nodeOf<BlockTree> {
					nodeOf<IfTree> {
						nodeOf<ConditionTree> {
							nodeOf<BooleanLiteralTree> {}
							end()
						}
						nodeOf<BlockTree> {
							nodeOf<IfTree> {
								nodeOf<ConditionTree> {
									nodeOf<BooleanLiteralTree> {}
									end()
								}
								nodeOf<BlockTree> {
									nodeOf<VariableTree> {
										nullNode()
									}
								}
							}
						}
						nodeOf<BlockTree> {
							nodeOf<IfTree> {
								nodeOf<ConditionTree> {
									nodeOf<BooleanLiteralTree> {}
									end()
								}
								nodeOf<BlockTree> {
									nodeOf<VariableTree> {
										nodeOf<NumberTree> {}
									}
								}
								nodeOf<BlockTree> {
									nodeOf<VariableTree> {
										nullNode()
									}
								}
							}
						}
					}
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
	fun `simple while statement`() {
		testInline("""
			vtype id lparen rparen lbrace
				while lparen boolstr rparen lbrace
					id assign id addsub num semi
				rbrace
				return num semi
			rbrace
		""".trimIndent()) {
			nodeOf<FunctionTree> {
				nodeOf<BlockTree> {
					nodeOf<WhileTree> {
						nodeOf<ConditionTree> {
							nodeOf<BooleanLiteralTree> {}
							end()
						}
						nodeOf<BlockTree> {
							nodeOf<VariableAssignTree> {
								nodeOf<AddSubTree> {
									nodeOf<IdentifierTree> {}
									nodeOf<NumberTree> {}
								}
							}
						}
					}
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
	fun `while statement with two booleans`() {
		testInline(
			"""
			vtype id lparen rparen lbrace
				while lparen boolstr comp boolstr rparen lbrace
					id assign id addsub num semi
				rbrace
				return num semi
			rbrace
		""".trimIndent()
		) {
			nodeOf<FunctionTree> {
				nodeOf<BlockTree> {
					nodeOf<WhileTree> {
						nodeOf<ConditionTree> {
							nodeOf<BooleanLiteralTree> {}
							nodeOf<BooleanLiteralTree> {}
							end()
						}
						nodeOf<BlockTree> {
							nodeOf<VariableAssignTree> {
								nodeOf<AddSubTree> {
									nodeOf<IdentifierTree> {}
									nodeOf<NumberTree> {}
								}
							}
						}
					}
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
	fun `while statement with three booleans`() {
		testInline(
			"""
			vtype id lparen rparen lbrace
				while lparen boolstr comp boolstr comp boolstr rparen lbrace
					id assign id addsub num semi
				rbrace
				return num semi
			rbrace
		""".trimIndent()
		) {
			nodeOf<FunctionTree> {
				nodeOf<BlockTree> {
					nodeOf<WhileTree> {
						nodeOf<ConditionTree> {
							nodeOf<BooleanLiteralTree> {}
							nodeOf<BooleanLiteralTree> {}
							nodeOf<BooleanLiteralTree> {}
							end()
						}
						nodeOf<BlockTree> {
							nodeOf<VariableAssignTree> {
								nodeOf<AddSubTree> {
									nodeOf<IdentifierTree> {}
									nodeOf<NumberTree> {}
								}
							}
						}
					}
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
	fun `nested while statements`() {
		testInline(
			"""
			vtype id lparen rparen lbrace
				while lparen boolstr rparen lbrace
					while lparen boolstr rparen lbrace
						id assign id addsub num semi
					rbrace
				rbrace
				return num semi
			rbrace
		""".trimIndent()
		) {
			nodeOf<FunctionTree> {
				nodeOf<BlockTree> {
					nodeOf<WhileTree> {
						nodeOf<ConditionTree> {
							nodeOf<BooleanLiteralTree> {}
							end()
						}
						nodeOf<BlockTree> {
							nodeOf<WhileTree> {
								nodeOf<ConditionTree> {
									nodeOf<BooleanLiteralTree> {}
									end()
								}
								nodeOf<BlockTree> {
									nodeOf<VariableAssignTree> {
										nodeOf<AddSubTree> {
											nodeOf<IdentifierTree> {}
											nodeOf<NumberTree> {}
										}
									}
								}
							}
						}
					}
					end()
				}
				nodeOf<ReturnTree> {
					nodeOf<NumberTree> {}
				}
			}
			end()
		}
	}
}
