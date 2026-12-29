# JavaScript (ECMAScript 2025) Compiler Frontend

> **Quick Note:** Run `.\scripts\build.ps1 -Clean` after cloning or cleaning to automatically regenerate `src/main/java/generated/` from `grammar/*.g4` and compile all Java sources into `out/`.

A complete **ECMAScript 2025 (ES2025) Compiler Frontend** built from scratch in **Java** and **ANTLR 4.13.2**, implementing lexical analysis, left-recursive syntactic analysis, an **ESTree-compliant Abstract Syntax Tree (AST)** using the **Composite Design Pattern**, lexical/function **semantic scope checking**, safe semantic linting, ESTree JSON export, tree statistics, and an offline interactive AST explorer.

---

## Architecture & Pipeline

```text
Source (.js)
   │
   ▼
JSLexer (130 tokens, TEMPLATE mode stack, HIDDEN channel)
   │
   ▼
JSParser (82 rules, 214 #Labels, 12-level precedence expression rule)
   │
   ├── [errors > 0] ──► Report 1-based (line, column) diagnostics and stop
   │
   ▼ [0 lexical & syntax errors]
ASTBuilderVisitor (214/214 overrides, 0 getChild() calls)
   │
   ▼
ESTree AST (71 classes: ASTNode + 70 concrete nodes) ──► Pretty-Printer
   │
   ▼ [--check-scope / --strict-scope]
ScopeChecker (Deque<Set<String>> lexical & function scope validation)
```

### Core Components

1. **Lexical Analyzer (`grammar/JSLexer.g4`):**
   - **130 symbolic tokens** and **17 fragments** across `DEFAULT_MODE` and `TEMPLATE` mode.
   - Longest-match operator ordering (`>>>=` down to single-char operators) and reserved keywords prioritized ahead of `IDENTIFIER`.
   - Full ES2025 numeric literals (`_`-separated integers, floats, scientific notation, hex `0x`, octal `0o`, binary `0b`, and `BigInt` `n`), Unicode identifiers (`\p{L}`), `#private` identifiers, single/double-quoted strings with escapes and `\r\n` line continuations.
   - Nested template literal support via `pushMode` / `popMode` (`TEMPLATE` mode with balanced `{ ... }` tracking).
   - Comments and whitespace routed to `channel(HIDDEN)` (hidden by default in token output, inspectable via `--show-comments` and `--show-ws`).
   - Explicit error tokens (`UNCLOSED_STRING`, `UNCLOSED_COMMENT`, `UNCLOSED_TEMPLATE`, `UNEXPECTED_CHAR`) reported with exact 1-based `(line, column)`. *(Note: inline regex literals `/pattern/flags` are intentionally out of scope.)*

2. **Syntactic Analyzer (`grammar/JSParser.g4`):**
   - **82 parser rules** and **214 unique `#Label` alternatives** (`tokenVocab = JSLexer`, zero embedded Java actions, compiles cleanly under `ANTLR4 -Werror -visitor -no-listener`).
   - Covers statements, destructuring patterns (with array elisions/holes and rest elements), control flow (`if/else`, `switch`, `for`, `for..in`, `for..of`, `for await..of`, `while`, `do..while`, `try/catch/finally` with optional catch binding, `with`, labels), classes (`extends`, `constructor`, `static {}` blocks, getters/setters, `#private` members, computed keys), ES modules (`import`/`export`, `import.meta`, dynamic `import()`), and all function forms (declarations, expressions, arrows, `async`/`await`, generators `function*`/`yield`/`yield*`, higher-order functions, IIFEs).
   - Single direct left-recursive `expression` rule encoding **12 precedence levels**, with `<assoc=right>` on exponentiation (`**`), ternary conditional (`?:`), and all 16 assignment operators.
   - Human-readable syntax diagnostics via `ParserErrorListener`.

3. **ESTree Abstract Syntax Tree (`src/main/java/ast/` & `ASTBuilderVisitor`):**
   - Built with the **Composite Design Pattern**: abstract base `ASTNode` (`prettyPrint(String indent)` + source `line`/`column`) extended by **70 concrete ESTree node classes** across 6 subpackages (`ast`, `ast.decl`, `ast.stmt`, `ast.expr`, `ast.pattern`, `ast.module`).
   - `ASTBuilderVisitor` (`extends JSParserBaseVisitor<ASTNode>`) overrides **all 214 labeled alternatives** bottom-up using strictly typed ANTLR context getters (`ctx.expression(0)`, `ctx.op.getText()`, etc.) with **zero `ctx.getChild(i)`** calls.
   - Distinguishes `LogicalExpression` (`&&`, `||`, `??`) from `BinaryExpression`, preserves sparse array holes (`[1, , 3]` → `null`) vs trailing commas (`[1, 2,]`), and enforces ESTree's `TemplateLiteral` invariant (`quasis.size() == expressions.size() + 1`).
   - Strictly skips AST construction if any lexical or syntax error is detected.

4. **Semantic Scope Analyzer (`src/main/java/compiler/ScopeChecker.java`):**
   - Stack-based lexical and function scope checker backed by `Deque<Set<String>>`.
   - Distinguishes block-scoped `let`/`const` from function-scoped `var`, supports hoisted function declarations and ES imports, and avoids false positives on non-computed member properties (`obj.prop`), object keys, and statement labels.
   - Detects undeclared identifier usage and duplicate declarations in the same scope with exact `(line, column)` diagnostics, with optional `--strict-scope` mode to disable pre-seeded standard JS globals (`console`, `Math`, `Promise`, etc.).

---

## Visual Architecture

### Composite AST Class Hierarchy (UML)
![ESTree AST UML Class Diagram](docs/ast_uml.svg)

*(Mermaid source: [docs/ast_uml.mmd](docs/ast_uml.mmd))*

### AST Structure & Operator Associativity
![AST Examples and Associativity](docs/ast_examples.svg)

---

## Project Structure

```text
js-es2025-compiler/
├── docs/
│   ├── ast_uml.mmd                     # Mermaid UML diagram for AST hierarchy
│   ├── ast_uml.svg                     # Vector UML class diagram
│   └── ast_examples.svg                # Vector AST & associativity diagrams
├── grammar/
│   ├── JSLexer.g4                      # ES2025 lexical grammar (130 tokens, 17 fragments)
│   └── JSParser.g4                     # ES2025 parser grammar (82 rules, 214 #Labels)
├── lib/
│   └── README.md                       # Instructions for antlr-4.13.2-complete.jar
├── scripts/
│   ├── build.ps1                       # ANTLR4 (-visitor -no-listener) + javac build script
│   ├── run.ps1                         # UTF-8 runner for compiler.Main
│   └── test.ps1                        # Automated end-to-end test runner (PASS/FAIL summary)
├── src/main/java/
│   ├── ast/                            # ASTNode (abstract), Program
│   │   ├── decl/                       # 8 declaration & class AST classes
│   │   ├── stmt/                       # 20 statement & control-flow AST classes
│   │   ├── expr/                       # 29 expression & leaf AST classes
│   │   ├── pattern/                    # 4 destructuring pattern AST classes
│   │   └── module/                     # 8 ES module import/export AST classes
│   ├── compiler/
│   │   ├── Main.java                   # CLI driver
│   │   ├── ASTBuilderVisitor.java      # 214 @Override visit methods (0 getChild)
│   │   ├── ASTJsonExporter.java        # Standard ESTree JSON exporter (--json)
│   │   ├── ASTVisualizer.java          # Self-contained offline HTML AST explorer (--visualize)
│   │   ├── ASTStats.java               # Parse Tree vs AST reduction & depth metrics (--stats)
│   │   ├── SemanticLinter.java         # Safe semantic lint checks (--lint)
│   │   ├── ScopeChecker.java           # Lexical & function scope analyzer (--check-scope)
│   │   ├── TokenFormatter.java         # Formatted token stream printer
│   │   ├── LexerErrorListener.java     # Lexical diagnostic collector
│   │   └── ParserErrorListener.java    # Human-readable syntax diagnostic collector
│   └── generated/                      # ANTLR4 generated sources (gitignored)
├── tests/
│   ├── valid/                          # Core ES2025 lexical/syntactic tests
│   ├── special-cases/                  # Escapes, line continuations, nested templates
│   ├── errors/                         # Unterminated strings, comments, templates, bad chars
│   ├── phase2/                         # Control flow, functions, precedence, syntax errors
│   └── phase3/                         # Full AST, modules, classes, patterns, scope errors
├── .gitignore
└── README.md
```

---

## Getting Started

### Prerequisites
- **JDK 17+** (verified on OpenJDK 21) with `java` and `javac` on `PATH`.
- **ANTLR 4.13.2 complete JAR** placed at `lib/antlr-4.13.2-complete.jar` (see [lib/README.md](lib/README.md)).
- **Windows PowerShell** (or equivalent `java`/`javac` invocation on Linux/macOS).

### Build & Run

```powershell
# Clean and generate ANTLR4 sources (-visitor -no-listener) + compile all 85 Java files
.\scripts\build.ps1 -Clean

# Run the automated end-to-end test suite (Phase 1, 2, 3, and v1.1 tools)
.\scripts\test.ps1

# Default: Lex -> Parse -> Build & Pretty-Print ESTree AST (skipped on errors)
.\scripts\run.ps1 tests\phase3\01_pdf_example_add.js

# Export standard ESTree JSON (compatible with astexplorer.net / ConvertFrom-Json)
.\scripts\run.ps1 --json tests\phase3\01_pdf_example_add.js

# Generate an offline interactive HTML AST explorer (default: out/<name>.ast.html)
.\scripts\run.ps1 --visualize tests\phase3\01_pdf_example_add.js
.\scripts\run.ps1 --visualize --out out\custom.ast.html tests\phase3\01_pdf_example_add.js

# Print Parse Tree vs AST node counts, reduction %, and max depth
.\scripts\run.ps1 --stats tests\phase3\01_pdf_example_add.js

# Run safe semantic lint checks (const init/reassign, return, break/continue, await, yield)
.\scripts\run.ps1 --lint tests\phase3\lint_cases.js

# Run with semantic scope checking
.\scripts\run.ps1 --ast --check-scope tests\phase3\bonus_scope_errors.js
.\scripts\run.ps1 --strict-scope tests\phase3\bonus_scope_errors.js

# Inspect token stream (lexical analysis only)
.\scripts\run.ps1 --lexer-only tests\valid\es2025_basics.js

# Inspect indented ANTLR Parse Tree
.\scripts\run.ps1 --tree tests\phase2\precedence_and_associativity.js

# Syntax check only (error summaries)
.\scripts\run.ps1 --parse tests\phase3\error_syntax_1.js
```

### CLI Options

| Flag | Description |
|---|---|
| `--ast` | Build and pretty-print the ESTree Abstract Syntax Tree (default when valid) |
| `--json` | Export standard ESTree JSON (pure JSON on stdout when valid; omits `line`/`column` for direct `astexplorer.net` comparison; note `undefined` is exported as `Literal` with `raw: "undefined"` per the lexer token) |
| `--visualize` | Generate a self-contained offline HTML AST explorer (expand/collapse, search, zoom, category colors, inspector, ESTree JSON copy) under `out/<name>.ast.html` |
| `--out <path>` | Override output HTML path for `--visualize` |
| `--stats` | Compare Parse Tree vs AST total nodes (with/without `EOF`, excluding `HIDDEN`), category breakdown, reduction %, and max depth |
| `--lint` | Run 6 safe semantic checks (`const-init`, `no-const-assign` with shadowing support, `illegal-return`, `illegal-break`/`illegal-continue`, `await-outside-async`, `yield-outside-generator`) |
| `--check-scope` | Run semantic scope checking with standard JS globals pre-allowed |
| `--strict-scope` | Run semantic scope checking without pre-seeded standard JS globals |
| `--lexer-only` | Run lexical analysis only and print the token stream |
| `--parse` | Run lexer & parser and print error summaries only |
| `--tree` | Print the indented Parse Tree with `#Label` rule headers |
| `--show-ws` | Include `WS` tokens in `--lexer-only` output |
| `--show-comments` | Include comment tokens in `--lexer-only` output |
| `--errors-only` | Suppress token/tree/AST output and print error summaries only |
| `-h`, `--help` | Display usage information |

---

## Sample Output

Input (`function add(a, b) { let s = a + b; return s; }`):

```text
Lexical Errors: 0

Syntax Errors: 0

Abstract Syntax Tree (AST)
---
Program
  body:
    FunctionDeclaration
      id: Identifier [add]
      params:
        Identifier [a]
        Identifier [b]
      body: BlockStatement
        body:
          VariableDeclaration [let]
            declarations:
              VariableDeclarator
                id: Identifier [s]
                init: BinaryExpression [+]
                  left: Identifier [a]
                  right: Identifier [b]
          ReturnStatement
            argument: Identifier [s]
```

---

## Test Suite Summary

| Test File | Lexical Errors | Syntax Errors | AST Built | Notes |
|---|---:|---:|:---:|---|
| `tests/valid/es2025_basics.js` | 0 | 0 | Yes | 205 tokens; 0 errors under `--check-scope` |
| `tests/special-cases/strings_and_templates.js` | 0 | 0 | Yes | 82 tokens; nested template literals & escapes |
| `tests/errors/strings_and_chars.js` | 4 | 4* | No | Unterminated strings & invalid characters |
| `tests/errors/unclosed_comment.js` | 1 | 1* | No | Unterminated block comment |
| `tests/errors/unclosed_template.js` | 1 | 1* | No | Unterminated template literal |
| `tests/phase2/valid_statements_and_functions.js` | 0 | 0 | Yes | 817 tokens; full statements, classes, functions |
| `tests/phase2/precedence_and_associativity.js` | 0 | 0 | Yes | 193 tokens; all 12 precedence levels |
| `tests/phase2/syntax_errors.js` | 0 | 6 | No | Syntax diagnostics; AST skipped |
| `tests/phase3/01_pdf_example_add.js` | 0 | 0 | Yes | Core declarations & function AST |
| `tests/phase3/02_precedence_associativity.js` | 0 | 0 | Yes | Left (`1+2+3`) & right (`2**3**2`, `a=b=3`) associativity |
| `tests/phase3/03_control_flow.js` | 0 | 0 | Yes | `if`, `switch`, loops, `try/catch/finally`, `with`, labels |
| `tests/phase3/04_functions_classes.js` | 0 | 0 | Yes | Async/generators, classes, `#private`, destructuring |
| `tests/phase3/05_modules_expressions.js` | 0 | 0 | Yes | `import`/`export`, `import.meta`, tagged templates, holes |
| `tests/phase3/06_export_default_and_patterns.js` | 0 | 0 | Yes | IIFEs, nested `new`, deep destructuring, `export default class` |
| `tests/phase3/error_syntax_1.js` | 0 | 3 | No | Syntax errors reported with `(line, col)`; AST skipped |
| `tests/phase3/error_syntax_2.js` | 0 | 5 | No | Syntax errors reported with `(line, col)`; AST skipped |
| `tests/phase3/bonus_scope_errors.js` | 0 | 0 | Yes | Detects 4 scope errors (`--check-scope`), 5 (`--strict-scope`) |

*\*Cascading parser errors caused by lexical error tokens; AST construction is always skipped when any lexical or syntax error occurs.*
