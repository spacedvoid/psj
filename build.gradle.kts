plugins {
	kotlin("jvm") version "2.3.20"
	application
}

group = "io.github.spacedvoid"
version = "1.0.0"

repositories {
	mavenCentral()
}

dependencies {
	testImplementation(kotlin("test"))
}

kotlin {
	jvmToolchain(21)
}

application {
	mainClass = "io.github.spacedvoid.psj.PsjParserKt"
}

tasks.test {
	useJUnitPlatform()
}

tasks.startScripts {
	applicationName = "syntax_analyzer"
}

distributions {
	main {
		contents {
			from(tasks.kotlinSourcesJar) {
				into("src")
			}
			from("README.md") {
				into(".")
			}
			into("docs") {
				from("cfg.md", "slr-table.png")
			}
		}
	}
}
