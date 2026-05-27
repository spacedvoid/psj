/*
 * Copyright 2026 spacedvoid
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.github.spacedvoid.psj

import java.io.CharArrayWriter
import java.io.LineNumberReader
import java.io.Reader

/**
 * Translates tokens from the given [source].
 *
 * Acts as the separator from LR parsing, providing the [shift] operation.
 */
class TokenProvider(source: Reader) {
	private val source: CharArray = CharArrayWriter().also { LineNumberReader(source).transferTo(it) }.toCharArray()
	private val tokens: List<Token>
	private val lineStarts: List<Int>

	// Shouldn't really be this long, but it would be better than *initializing* with a separate function
	init {
		val result = mutableListOf<Token>()
		val lines = mutableListOf(0)
		var i = 0
		while(i < this.source.size) {
			when(this.source[i]) {
				' ', '\t' -> i++
				'\n' -> {
					i++
					lines += i
				}
				else -> break
			}
		}
		while(i < this.source.size) {
			var len = 0
			while(i + len < this.source.size && when(this.source[i + len]) { ' ', '\t', '\n' -> false; else -> true }) len++
			val token = String(this.source, i, len)
			val type = (Token.Type.values[token]
				?: throw IllegalArgumentException("Unknown token at line ${lines.size}, column ${i + len - lines.last()}: $token"))
			result += Token(type, i)
			i += len
			while(i < this.source.size) {
				when(this.source[i]) {
					' ', '\t' -> i++
					'\n' -> {
						i++
						lines += i
					}
					else -> break
				}
			}
		}
		lines += this.source.size + 1
		this.tokens = result
		this.lineStarts = lines
	}

	private val iterator = this.tokens.iterator()

	/**
	 * The token right after the separator, or the first token of the right substring.
	 */
	var next: Token = if(this.iterator.hasNext()) this.iterator.next() else Token(Token.Type.END, -1)
		private set

	/**
	 * Shifts the separator and returns the skipped token.
	 */
	fun shift(): Token = this.next.also {
		this.next = if(this.iterator.hasNext()) this.iterator.next() else Token(Token.Type.END, -1)
	}

	/**
	 * Returns a user-friendly string that highlights the given [token] from the source code's corresponding line.
	 *
	 * Position of [EOF][Token.Type.END] or invalid tokens are not available.
	 */
	fun highlight(token: Token): String {
		if(token.pos !in this.source.indices)
			return if(token.type == Token.Type.END && this.tokens.isNotEmpty()) highlight(this.tokens.last())
			else "Position information unavailable"
		val lineIndex = this.lineStarts.binarySearch(token.pos).let { if(it >= 0) it else -it - 2 }
		val lineLength = this.lineStarts[lineIndex + 1] - this.lineStarts[lineIndex] - 1
		val lineStr = String(this.source, this.lineStarts[lineIndex], lineLength)
		val columnIndex = token.pos - this.lineStarts[lineIndex] + 3 * lineStr.count { it == '\t' }
		return """
			At line ${lineIndex + 1} column ${columnIndex + 1}:
			$lineStr
			${" ".repeat(columnIndex)}^${"~".repeat(token.type.toString().length - 1)}
		""".trimIndent()
	}
}
