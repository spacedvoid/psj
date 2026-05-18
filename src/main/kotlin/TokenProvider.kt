/*
 * Copyright 2026 spacedvoid
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.github.spacedvoid.psj

import java.io.InputStream
import java.io.InputStreamReader
import java.io.LineNumberReader
import java.nio.charset.StandardCharsets
import java.util.Scanner

/**
 * Translates token from the given [source] file, additionally with a [lineNumber].
 *
 * Acts as the separator from LR parsing, providing the [shift] operation.
 */
class TokenProvider(source: InputStream) {
	private val lineNumberReader = LineNumberReader(InputStreamReader(source, StandardCharsets.UTF_8))
	private val scanner = Scanner(this.lineNumberReader)

	var next: Token
		private set
	val lineNumber: Int by this.lineNumberReader::lineNumber

	init {
		this.next = if(this.scanner.hasNext()) Token.values.getValue(scanner.next()) else Token.END
	}

	operator fun hasNext(): Boolean = this.next != Token.END

	fun shift() {
		this.next = if(this.scanner.hasNext()) Token.values.getValue(scanner.next()) else Token.END
	}
}
