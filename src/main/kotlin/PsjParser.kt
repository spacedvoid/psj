/*
 * Copyright 2026 spacedvoid
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.github.spacedvoid.psj

import kotlin.io.path.Path
import kotlin.io.path.exists
import kotlin.io.path.isRegularFile
import java.nio.charset.StandardCharsets
import java.nio.file.Path
import java.util.Scanner

fun main(args: Array<String>) {
	require(args.size == 1) { "Requires an input file" }
	val file = Path(args[0])
	require(file.exists() && file.isRegularFile()) { "File ${args[0]} cannot be found or is not a file" }
	parse(file)
}

private fun parse(source: Path) = Scanner(source, StandardCharsets.UTF_8).use {

}
