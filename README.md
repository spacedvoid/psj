# Parser for Simplified Java

Syntax analyzer for a random assignment.

Base CFG, which is a simplified version of Java, is described in [cfg.md](docs/cfg.md).

### Run

```
gradlew run <token_file>
```

The token file should only consist of the terminals used in the CFG,
and whitespace characters including `\n`, `\r`, `\t`, and `' '`.
