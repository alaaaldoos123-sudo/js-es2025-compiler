# JavaScript (ECMAScript 2025) Compiler Frontend

A modular, specification-compliant **ECMAScript 2025 (ES2025) Compiler Frontend** built in **Java** using **ANTLR4** on Windows.

---

## Architecture Overview (2-Phase Pipeline)

This compiler frontend separates lexical analysis and syntactic analysis into two distinct, cleanly decoupled ANTLR4 grammars:

1. **Phase 1 — Lexical Analyzer (`grammar/JSLexer.g4`)**
   - Tokenizes ES2025 source code into a structured token stream (`lexer grammar JSLexer;`).
   - Supports reserved keywords, boolean/null literals, numeric literals (`INTEGER`, `FLOAT`, `HEX_NUMBER`, `OCTAL_NUMBER`, `BINARY_NUMBER`, `BIGINT`, scientific notation, `_` numeric separators), operators, punctuation, and identifiers.
   - Routes single-line and multi-line comments to `-> channel(HIDDEN)` so Phase 1 can inspect them while Phase 2 ignores them automatically.
   - Handles `'...'` and `"..."` string literals (escape sequences and `\` line continuations) as well as multi-line template literals (`` `...` ``) using **ANTLR4 Lexer Modes**.
   - Reports exact `(Line, Column)` lexical errors via a catch-all error rule and custom `ErrorListener`.

2. **Phase 2 — Syntactic Analyzer (`grammar/JSParser.g4`)**
   - Consumes the Phase 1 token vocabulary (`parser grammar JSParser; options { tokenVocab = JSLexer; }`).
   - Constructs a Parse Tree supporting simple and compound statements, blocks, all JavaScript function forms (declarations, anonymous, arrow, `async`/`await`, generators, higher-order functions, IIFEs), and a 12-level direct left-recursive `expression` rule with explicit `<assoc=right>` associativity for `**`, `?:`, and assignment operators.

---

## Repository Structure

```text
js-es2025-compiler/
├── grammar/                  # ANTLR4 .g4 grammars (JSLexer.g4, JSParser.g4)
├── lib/                      # ANTLR4 complete JAR (antlr-4.13.x-complete.jar)
├── src/
│   └── main/
│       └── java/
│           ├── generated/    # ANTLR4 auto-generated Java sources (package: generated)
│           └── compiler/     # Driver, custom ErrorListeners, and output formatters
├── tests/
│   ├── valid/                # Valid ES2025 test cases
│   ├── special-cases/        # Edge cases (template nesting, numeric separators, etc.)
│   └── errors/               # Invalid input cases for lexical/syntax error verification
├── scripts/
│   ├── build.ps1             # Generates ANTLR4 Java files and compiles into out/
│   └── run.ps1               # Executes the compiler driver against a target JS file
├── .gitignore
└── README.md
```

---

## Prerequisites & Setup (Windows)

1. **Java Development Kit (JDK 17+)** — JDK 21 LTS recommended (`java` and `javac` available on `PATH`).
2. **ANTLR4 Complete JAR** — Download `antlr-4.13.x-complete.jar` (e.g., `antlr-4.13.2-complete.jar`) from [antlr.org/download.html](https://www.antlr.org/download.html) and place it inside [`lib/`](lib/README.md).
3. **PowerShell Execution Policy** — If local script execution is restricted, allow scripts for the current user:
   ```powershell
   Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
   ```

---

## Build & Run

From the repository root in PowerShell:

```powershell
# Generate ANTLR4 sources (into src/main/java/generated) and compile all Java sources (into out/)
.\scripts\build.ps1

# Clean build artifacts before rebuilding
.\scripts\build.ps1 -Clean

# Run the compiler driver on a test file
.\scripts\run.ps1 tests\valid\es2025_basics.js

# Build and run in one command
.\scripts\run.ps1 -Build tests\special-cases\strings_and_templates.js
```

---

## Development Roadmap

- [x] **Step 1:** Project structure, Git configuration, Windows PowerShell tooling, and repository documentation
- [x] **Step 2 (Phase 1):** `JSLexer.g4` specification, lexical error listener, and token-stream driver
- [ ] **Step 3 (Phase 2):** `JSParser.g4` grammar, syntax error reporting, and full ES2025 test suite verification
