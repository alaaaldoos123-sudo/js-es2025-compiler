# JavaScript (ECMAScript 2025) Compiler Frontend

An **ECMAScript 2025 (ES2025) Compiler Frontend** built in **Java** using **ANTLR 4.13.2** on Windows (Damascus University — Faculty of Information Engineering, 4th Year AI, Compilers Lab).

---

## Project Status

- **Phase 1 — Lexical Analysis (`grammar/JSLexer.g4`):** Complete. Produces 130 symbolic tokens (`DEFAULT_MODE` + `TEMPLATE` mode) and 17 fragments, supports reserved keywords before `IDENTIFIER`, numeric literals with `_` separators and `BigInt` (`10`/`16`/`8`/`2`), single/double-quoted strings with escapes and `\r\n` line continuations, nested template literals via `pushMode`/`popMode`, `HIDDEN` comments/whitespace (hidden by default in output, optional via `--show-comments` / `--show-ws`), and exact 1-based `(line, column)` lexical error reporting. *(Known limit: regex literals `/pattern/flags` are not tokenized yet.)*
- **Phase 2 — Syntactic Analysis (`grammar/JSParser.g4`):** Complete. Contains 76 parser rules (`tokenVocab = JSLexer`, zero embedded Java code), 21 non-empty `statement` alternatives, classes with `#private` members, `import`/`export`, destructuring, all required function forms (declarations, anonymous/named expressions, arrows, `async`/`await`, generators with `yield`/`yield*`, higher-order functions, IIFEs), `new`/`new.target`, a single direct left-recursive 12-level `expression` rule (`<assoc=right>` on `**`, `?:`, and 16 assignment operators), indented `#RuleLabel` Parse Tree output, and readable syntax diagnostics via `ParserErrorListener`.
- **Phase 3 — AST & Semantic Analysis:** Planned next (AST construction in Java, escape/line-continuation evaluation, `const` initializer checks, `break`/`continue`/`return` scope checks, `await`/`yield` context checks including inner regular functions resetting `async`/`generator` context, assignment LHS validation, and `#private` member checks).

### Reports
- Phase 1 (Arabic): [Phase1_Lexer_Report.pdf](docs/Phase1_Lexer_Report.pdf) · [Phase1_Lexer_Report.html](docs/Phase1_Lexer_Report.html)
- Phase 2 (Arabic): [Phase2_Parser_Report.pdf](docs/Phase2_Parser_Report.pdf) · [Phase2_Parser_Report.html](docs/Phase2_Parser_Report.html)

---

## Repository Structure

```text
js-es2025-compiler/
├── docs/
│   ├── Phase1_Lexer_Report.html
│   ├── Phase1_Lexer_Report.pdf
│   ├── Phase2_Parser_Report.html
│   └── Phase2_Parser_Report.pdf
├── grammar/
│   ├── JSLexer.g4              # Phase 1 lexical grammar (130 tokens, 17 fragments, 231 lines)
│   └── JSParser.g4             # Phase 2 parser grammar (76 rules, 519 lines)
├── lib/
│   ├── antlr-4.13.2-complete.jar
│   └── README.md
├── scripts/
│   ├── build.ps1               # Runs ANTLR4 (lexer then parser) and compiles Java sources to out/
│   └── run.ps1                 # Runs compiler.Main with UTF-8 encoding
├── src/
│   └── main/
│       └── java/
│           ├── compiler/
│           │   ├── Main.java
│           │   ├── TokenFormatter.java
│           │   ├── LexerErrorListener.java
│           │   └── ParserErrorListener.java
│           └── generated/      # ANTLR4 generated Java files & .tokens (package: generated)
├── tests/
│   ├── valid/
│   │   └── es2025_basics.js
│   ├── special-cases/
│   │   └── strings_and_templates.js
│   ├── errors/
│   │   ├── strings_and_chars.js
│   │   ├── unclosed_comment.js
│   │   └── unclosed_template.js
│   └── phase2/
│       ├── valid_statements_and_functions.js
│       ├── precedence_and_associativity.js
│       └── syntax_errors.js
├── .gitignore
└── README.md
```

---

## Prerequisites

1. **JDK 17+** (verified with `OpenJDK 21.0.13.0.2 LTS`), with `java` and `javac` available on `PATH`.
   - If `java` is not on your global `PATH`, set it for the current PowerShell session:
     ```powershell
     $env:JAVA_HOME = "C:\Users\alaaa\.jdks\ms-21.0.13.0.2"
     $env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
     ```
2. **ANTLR 4.13.2 complete JAR** located in `lib/antlr-4.13.2-complete.jar`.
3. **PowerShell execution policy** (if scripts are blocked):
   ```powershell
   Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
   ```

---

## Build & Run Commands

All commands run from the repository root in Windows PowerShell:

```powershell
# Generate JSLexer then JSParser (using -lib src/main/java/generated) and compile into out/
.\scripts\build.ps1

# Clean out/ and generated files before rebuilding
.\scripts\build.ps1 -Clean

# Show CLI help
.\scripts\run.ps1 --help
```

### CLI Options (`compiler.Main`)

| Flag | Description |
|---|---|
| `--lexer-only` | Run Phase 1 only (prints `Tokens Found` and `Lexical Errors: N`) |
| `--parse` | Run Phase 1 & Phase 2 and print error summaries only |
| `--tree` | Run Phase 1 & Phase 2 and print the indented Parse Tree with `#RuleLabel` headers |
| `--show-ws` | Include `WS` tokens in `--lexer-only` output |
| `--show-comments` | Include `SINGLE_LINE_COMMENT` / `MULTI_LINE_COMMENT` tokens in `--lexer-only` output |
| `--errors-only` | Suppress token table / Parse Tree and print only error summaries |
| `-h`, `--help` | Show usage and flags |

*(Default with no mode flag runs Phase 1 & Phase 2 and prints `Lexical Errors: N`, the Parse Tree, and `Syntax Errors: N` on `System.out`.)*

---

## Running Tests & Verified Results

```powershell
# Phase 1 tests
.\scripts\run.ps1 --lexer-only tests\valid\es2025_basics.js
.\scripts\run.ps1 --lexer-only tests\special-cases\strings_and_templates.js
.\scripts\run.ps1 --lexer-only tests\errors\strings_and_chars.js
.\scripts\run.ps1 --lexer-only tests\errors\unclosed_comment.js
.\scripts\run.ps1 --lexer-only tests\errors\unclosed_template.js

# Phase 2 tests
.\scripts\run.ps1 --parse tests\phase2\valid_statements_and_functions.js
.\scripts\run.ps1 --tree  tests\phase2\precedence_and_associativity.js
.\scripts\run.ps1 --errors-only tests\phase2\syntax_errors.js
```

| Test File | Printed Tokens (`--lexer-only`) | Lexical Errors | Syntax Errors | Exit Code (`--parse`) |
|---|---:|---:|---:|---:|
| `tests/valid/es2025_basics.js` | 205 | 0 | 0 | 0 |
| `tests/special-cases/strings_and_templates.js` | 82 | 0 | 0 | 0 |
| `tests/phase2/valid_statements_and_functions.js` | 817 | 0 | 0 | 0 |
| `tests/phase2/precedence_and_associativity.js` | 193 | 0 | 0 | 0 |
| `tests/errors/strings_and_chars.js` | 20 | 4 | 4* | 1 |
| `tests/errors/unclosed_comment.js` | 5 | 1 | 1* | 1 |
| `tests/errors/unclosed_template.js` | 8 | 1 | 1* | 1 |
| `tests/phase2/syntax_errors.js` | 30 | 0 | 6 | 1 |
| `Special_Cases_Part1.js` *(external TA file)* | 313 | 0 | 0 | 0 |
| `Model_A_Tests.js` *(external TA model, positive)* | 793 | 0 | 0 | 0 |
| `Model_A_Tests.js` *(11 negative cases, each isolated)* | — | 0 | 1–3 each (11/11 rejected) | 1 |

*\*Cascading syntax errors produced when a file containing lexical error tokens is passed directly to `JSParser`.*

Printed token counts exclude `WS`, comments, and error tokens (default `TokenFormatter` behavior).
