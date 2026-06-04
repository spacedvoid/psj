/*
 * Copyright 2026 spacedvoid
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.github.spacedvoid.psj

import java.io.CharArrayWriter
import java.io.Reader

/**
 * Creates a [TokenProvider] from the given [source].
 */
fun TokenProvider(source: Reader): TokenProvider {
	val source = CharArrayWriter().also { source.transferTo(it) }.toCharArray()
	val result = mutableListOf<Token>()
	val lines = mutableListOf(0)
	var i = 0
	var lf = false
	while(i < source.size) {
		when(source[i]) {
			' ', '\t' -> i++
			'\r' -> {
				i++
				lf = true
			}
			'\n' -> {
				i++
				lines += i
				lf = false
			}
			else -> {
				if(lf) {
					lines += i
					lf = false
				}
				break
			}
		}
	}
	while(i < source.size) {
		var len = 1
		while(i + len < source.size && when(source[i + len]) {' ', '\t', '\n', '\r' -> false; else -> true }) len++
		val token = String(source, i, len)
		val type = (Token.Type.values[token]
			?: throw IllegalArgumentException("Unknown token at line ${lines.size}, column ${i - lines.last() + 1}: $token"))
		result += Token(type, i)
		i += len
		while(i < source.size) {
			when(source[i]) {
				' ', '\t' -> i++
				'\r' -> {
					i++
					lf = true
				}
				'\n' -> {
					i++
					lines += i
					lf = false
				}
				else -> {
					if(lf) {
						lines += i
						lf = false
					}
					break
				}
			}
		}
	}
	lines += source.size + 1
	return TokenProvider(source, result, lines)
}

/**
 * Acts as the separator from LR parsing, providing the [shift] operation.
 */
class TokenProvider internal constructor(
	private val source: CharArray,
	private val tokens: List<Token>,
	private val lineStarts: List<Int>
) {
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
