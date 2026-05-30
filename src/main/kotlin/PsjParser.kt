/*
 * Copyright 2026 spacedvoid
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.github.spacedvoid.psj

import kotlin.io.path.Path
import kotlin.io.path.createParentDirectories
import kotlin.io.path.exists
import kotlin.io.path.isRegularFile
import java.io.PrintStream
import java.io.Reader
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.StandardOpenOption

fun main(args: Array<String>) {
	require(args.isNotEmpty()) { "Requires an input file" }
	val file = Path(args[0])
	require(file.exists() && file.isRegularFile()) { "File ${args[0]} cannot be found or is not a file" }
	val ast = Files.newBufferedReader(file, StandardCharsets.UTF_8).use { parse(it) }
		?: throw IllegalArgumentException("Parse failed, see above for details")
	println("Resulting AST:")
	ast.printTo(System.out, 0)
	println()
	if(args.size >= 2) {
		val out = Path(args[1])
		out.createParentDirectories()
		PrintStream(
			Files.newOutputStream(out, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.CREATE),
			false,
			StandardCharsets.UTF_8
		).use {
			ast.printTo(it, 0)
			it.println()
		}
		println("Output also written to $out")
	}
}

/**
 * Parses the [source] into an [AST][Tree].
 */
fun parse(source: Reader): Tree? {
	val tokenProvider = TokenProvider(source)
	val elements = mutableListOf<Element>()
	val stateStack = ArrayDeque<SlrState>()
	stateStack += SlrState.State0
	while(true) {
		assert(stateStack.isNotEmpty()) { "Cannot proceed with empty state\nElements: $elements" }
		when(stateStack.last().action(tokenProvider.next).invoke(stateStack, tokenProvider, elements)) {
			TokenAcceptResult.CONTINUE -> continue
			TokenAcceptResult.REJECT -> return null
			TokenAcceptResult.ACCEPT -> break
		}
	}
	assert(elements.size == 1 && elements[0] is NonTerminal) {
		"Expected 1 non-terminal to be left, found ${elements.size}:\n$elements"
	}
	return (elements[0] as NonTerminal).toAST()
}
