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
class ClassDeclarationTest {
	@Test
	fun `simple class`() {
		testInline("class id lbrace rbrace") {
			nodeOf<ClassTree> {
				end()
			}
			end()
		}
	}

	@Test
	fun `class with simple function`() {
		testInline("""
			class id lbrace
				vtype id lparen rparen lbrace
					return num semi
				rbrace
			rbrace
		""".trimIndent()) {
			nodeOf<ClassTree> {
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
			end()
		}
	}

	@Test
	fun `class with simple variable`() {
		testInline(
			"""
			class id lbrace
				vtype id semi
			rbrace
		""".trimIndent()
		) {
			nodeOf<ClassTree> {
				nodeOf<VariableTree> {
					nullNode()
				}
				end()
			}
			end()
		}
	}

	@Test
	fun `class with simple function and variable`() {
		testInline(
			"""
			class id lbrace
				vtype id semi
				vtype id lparen rparen lbrace
					return num semi
				rbrace
			rbrace
		""".trimIndent()
		) {
			nodeOf<ClassTree> {
				nodeOf<VariableTree> {
					nullNode()
				}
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
			end()
		}
		testInline(
			"""
			class id lbrace
				vtype id lparen rparen lbrace
					return num semi
				rbrace
				vtype id semi
			rbrace
		""".trimIndent()
		) {
			nodeOf<ClassTree> {
				// Note the order: ClassTree does not preserve the relative order of functions and variables
				nodeOf<VariableTree> {
					nullNode()
				}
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
			end()
		}
	}
}
