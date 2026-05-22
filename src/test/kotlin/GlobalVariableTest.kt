/*
 * Copyright 2026 spacedvoid
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.github.spacedvoid.psj

import kotlin.test.Ignore
import kotlin.test.Test

@Suppress("TestMethodWithoutAssertion")
class GlobalVariableTest {
	@Test
	fun `global variable declaration`() {
		testInline("vtype id semi") {
			nodeOf<VariableTree> {
				nullNode()
			}
			end()
		}
	}

	@Test
	fun `global variable with literal`() {
		testInline("vtype id assign literal semi") {
			nodeOf<VariableTree> {
				nodeOf<LiteralTree> {}
			}
			end()
		}
	}

	@Test
	@Ignore("Character, string, and boolean literals inside parenthesis are prohibited by the CFG")
	fun `global variable with character`() {
		testInline("vtype id assign character semi") {
			nodeOf<VariableTree> {
				nodeOf<CharacterTree> {}
			}
			end()
		}
	}

	@Test
	fun `global variable with boolean`() {
		testInline("vtype id assign boolstr semi") {
			nodeOf<VariableTree> {
				nodeOf<BooleanLiteralTree> {}
			}
			end()
		}
	}

	@Test
	fun `global variable with addition or subtraction`() {
		testInline("vtype id assign num addsub num semi") {
			nodeOf<VariableTree> {
				nodeOf<AddSubTree> {
					nodeOf<NumberTree> {}
					nodeOf<NumberTree> {}
				}
				end()
			}
			end()
		}
	}

	@Test
	fun `global variable with multiplication or division`() {
		testInline("vtype id assign num multdiv num semi") {
			nodeOf<VariableTree> {
				nodeOf<MultDivTree> {
					nodeOf<NumberTree> {}
					nodeOf<NumberTree> {}
				}
				end()
			}
			end()
		}
	}

	@Test
	fun `global variable with mixed operations`() {
		testInline("vtype id assign num addsub num multdiv num semi") {
			nodeOf<VariableTree> {
				nodeOf<AddSubTree> {
					nodeOf<NumberTree> {}
					nodeOf<MultDivTree> {
						nodeOf<NumberTree> {}
						nodeOf<NumberTree> {}
					}
				}
			}
			end()
		}
		testInline("vtype id assign num multdiv num addsub num semi") {
			nodeOf<VariableTree> {
				nodeOf<AddSubTree> {
					nodeOf<MultDivTree> {
						nodeOf<NumberTree> {}
						nodeOf<NumberTree> {}
					}
					nodeOf<NumberTree> {}
				}
			}
			end()
		}
	}

	@Test
	fun `global variable with parenthesis`() {
		testInline("vtype id assign lparen num addsub num rparen multdiv num semi") {
			nodeOf<VariableTree> {
				nodeOf<MultDivTree> {
					nodeOf<AddSubTree> {
						nodeOf<NumberTree> {}
						nodeOf<NumberTree> {}
					}
					nodeOf<NumberTree> {}
				}
			}
			end()
		}
		testInline("vtype id assign num addsub lparen num multdiv num rparen semi") {
			nodeOf<VariableTree> {
				nodeOf<AddSubTree> {
					nodeOf<NumberTree> {}
					nodeOf<MultDivTree> {
						nodeOf<NumberTree> {}
						nodeOf<NumberTree> {}
					}
				}
			}
			end()
		}
	}

	@Test
	fun `global variable using other variables`() {
		testInline("vtype id assign num addsub id multdiv num semi") {
			nodeOf<VariableTree> {
				nodeOf<AddSubTree> {
					nodeOf<NumberTree> {}
					nodeOf<MultDivTree> {
						nodeOf<IdentifierTree> {}
						nodeOf<NumberTree> {}
					}
				}
			}
			end()
		}
		testInline("vtype id assign id multdiv num addsub id semi") {
			nodeOf<VariableTree> {
				nodeOf<AddSubTree> {
					nodeOf<MultDivTree> {
						nodeOf<IdentifierTree> {}
						nodeOf<NumberTree> {}
					}
					nodeOf<IdentifierTree> {}
				}
			}
			end()
		}
	}
}
