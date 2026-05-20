/*
 * Copyright 2026 spacedvoid
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.github.spacedvoid.psj

import java.io.Reader

/**
 * Translates tokens from the given [source].
 *
 * Acts as the separator from LR parsing, providing the [shift] operation.
 */
class TokenProvider(source: Reader) {
	private val source = source.readText().toCharArray()
	private val tokens: List<Token>
	private val lineStarts: List<Int>

	init {
		val result = mutableListOf<Token>()
		val lines = mutableListOf<Int>()
		var i = 0
		while(i < this.source.size) {
			var j = i
			while(j < this.source.size && this.source[j] != ' ' && this.source[j] != '\n' && this.source[j] != '\r') j++
			val token = String(this.source, i, j)
			val type = (Token.Type.values[token]
				?: throw IllegalArgumentException("Unknown token at line ${lines.size + 1}, column ${j - (lines.lastOrNull() ?: 0)}: $token"))
			result += Token(type, i)
			while(j < this.source.size) {
				when(this.source[j]) {
					' ' -> j++
					'\t' -> j += 4
					'\n' -> {
						j++
						lines += j
					}
					'\r' if(j + 1 < this.source.size && this.source[j + 1] == '\n') -> {
						j += 2
						lines += j
					}
					else -> break
				}
			}
			i = j
		}
		this.tokens = result
		this.lineStarts = lines
	}

	private val iterator = this.tokens.iterator()

	var next: Token = if(this.iterator.hasNext()) this.iterator.next() else Token(Token.Type.END, -1)
		private set

	fun shift(): Token = this.next.also {
		if(this.iterator.hasNext()) this.iterator.next() else Token(Token.Type.END, -1)
	}

	fun highlight(token: Token): String {
		val lineNumber = this.lineStarts.binarySearch(token.pos).let { if(it >= 0) it + 1 else -it }
		val column = token.pos - this.lineStarts[lineNumber - 1]
		var lineEnd = this.lineStarts[lineNumber] - 1
		if(this.source[lineEnd] == '\r') lineEnd--
		return """
			At line $lineNumber column $column:
			${String(this.source, this.lineStarts[lineNumber - 1], lineEnd)}
			${" ".repeat(column)}${"~".repeat(token.type.toString().length)}
		""".trimIndent()
	}
}
