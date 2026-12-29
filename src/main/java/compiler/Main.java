package compiler;

import ast.ASTNode;
import generated.JSLexer;
import generated.JSParser;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.RuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ErrorNode;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        boolean lexerOnly = false;
        boolean parseMode = false;
        boolean showTree = false;
        boolean showAst = false;
        boolean jsonMode = false;
        boolean visualizeMode = false;
        boolean statsMode = false;
        boolean lintMode = false;
        boolean checkScope = false;
        boolean strictScope = false;
        boolean showWhitespace = false;
        boolean showComments = false;
        boolean errorsOnly = false;
        Path customOutPath = null;
        List<Path> inputFiles = new ArrayList<>();

        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            switch (arg) {
                case "-h", "--help" -> {
                    printUsage();
                    System.exit(0);
                }
                case "--lexer-only" -> lexerOnly = true;
                case "--parse" -> parseMode = true;
                case "--tree" -> showTree = true;
                case "--ast" -> showAst = true;
                case "--json" -> jsonMode = true;
                case "--visualize" -> visualizeMode = true;
                case "--stats" -> statsMode = true;
                case "--lint" -> lintMode = true;
                case "--check-scope" -> checkScope = true;
                case "--strict-scope" -> {
                    checkScope = true;
                    strictScope = true;
                }
                case "--out" -> {
                    if (i + 1 >= args.length) {
                        System.err.println("[CLI ERROR] Missing path after --out");
                        System.exit(1);
                    }
                    customOutPath = Path.of(args[++i]);
                }
                case "--show-ws" -> showWhitespace = true;
                case "--show-comments" -> showComments = true;
                case "--errors-only" -> errorsOnly = true;
                default -> inputFiles.add(Path.of(arg));
            }
        }

        if (inputFiles.isEmpty()) {
            printUsage();
            System.exit(1);
        }

        boolean explicitMode = lexerOnly || parseMode || showTree || showAst
                || jsonMode || visualizeMode || statsMode || lintMode;
        boolean runParser = !lexerOnly || parseMode || showTree || showAst
                || jsonMode || visualizeMode || statsMode || lintMode || checkScope;
        boolean printTree = showTree;
        boolean printAst = showAst || !explicitMode;
        boolean buildAst = printAst || jsonMode || visualizeMode || statsMode || lintMode || checkScope;
        boolean pureJsonOutput = jsonMode && !printTree && !printAst
                && !visualizeMode && !statsMode && !lintMode && !checkScope && !errorsOnly;

        boolean allSucceeded = true;
        for (int i = 0; i < inputFiles.size(); i++) {
            if (i > 0) {
                System.out.println();
            }
            Path outForFile = (inputFiles.size() == 1) ? customOutPath : null;
            if (!analyzeFile(
                    inputFiles.get(i),
                    inputFiles.size() > 1,
                    runParser,
                    printTree,
                    buildAst,
                    printAst,
                    jsonMode,
                    pureJsonOutput,
                    visualizeMode,
                    outForFile,
                    statsMode,
                    lintMode,
                    checkScope,
                    strictScope,
                    showWhitespace,
                    showComments,
                    errorsOnly
            )) {
                allSucceeded = false;
            }
        }

        System.exit(allSucceeded ? 0 : 1);
    }

    private static boolean analyzeFile(
            Path filePath,
            boolean printHeader,
            boolean runParser,
            boolean printTree,
            boolean buildAst,
            boolean printAst,
            boolean jsonMode,
            boolean pureJsonOutput,
            boolean visualizeMode,
            Path customOutPath,
            boolean statsMode,
            boolean lintMode,
            boolean checkScope,
            boolean strictScope,
            boolean showWhitespace,
            boolean showComments,
            boolean errorsOnly
    ) {
        if (!Files.isRegularFile(filePath)) {
            System.err.printf("[IO ERROR] File not found: %s%n", filePath);
            return false;
        }

        CharStream input;
        try {
            input = CharStreams.fromPath(filePath, StandardCharsets.UTF_8);
        } catch (IOException ex) {
            System.err.printf("[IO ERROR] Failed to read '%s': %s%n", filePath, ex.getMessage());
            return false;
        }

        JSLexer lexer = new JSLexer(input);
        LexerErrorListener lexerErrorListener = new LexerErrorListener();
        lexer.removeErrorListeners();
        lexer.addErrorListener(lexerErrorListener);

        if (printHeader && !pureJsonOutput) {
            System.out.printf("File: %s%n", filePath);
        }

        if (!runParser) {
            List<? extends Token> tokens = lexer.getAllTokens();
            collectTokenErrors(tokens, lexer, lexerErrorListener);

            if (!errorsOnly) {
                TokenFormatter formatter = new TokenFormatter(lexer.getVocabulary(), showWhitespace, showComments);
                formatter.printTokens(tokens, System.out);
                System.out.println();
            }

            lexerErrorListener.printErrors(System.out);
            return !lexerErrorListener.hasErrors();
        }

        CommonTokenStream tokenStream = new CommonTokenStream(lexer);
        tokenStream.fill();
        List<Token> allTokens = tokenStream.getTokens();
        collectTokenErrors(allTokens, lexer, lexerErrorListener);

        if (!pureJsonOutput) {
            lexerErrorListener.printErrors(System.out);
        }

        JSParser parser = new JSParser(tokenStream);
        ParserErrorListener parserErrorListener = new ParserErrorListener();
        parser.removeErrorListeners();
        parser.addErrorListener(parserErrorListener);

        ParseTree tree = parser.prog();

        if (printTree && !errorsOnly) {
            System.out.println();
            System.out.println("Parse Tree");
            System.out.println("---");
            printParseTree(tree, Arrays.asList(parser.getRuleNames()), System.out);
        }

        if (lexerErrorListener.hasErrors() || parserErrorListener.hasErrors()) {
            if (pureJsonOutput) {
                lexerErrorListener.printErrors(System.out);
            }
            System.out.println();
            parserErrorListener.printErrors(System.out);
            return false;
        }

        if (!pureJsonOutput) {
            System.out.println();
            parserErrorListener.printErrors(System.out);
        }

        boolean ok = true;
        if (buildAst) {
            ASTBuilderVisitor visitor = new ASTBuilderVisitor();
            ASTNode ast = visitor.visit(tree);

            if (printAst && !errorsOnly && ast != null) {
                System.out.println();
                System.out.println("Abstract Syntax Tree (AST)");
                System.out.println("---");
                System.out.println(ast.prettyPrint(""));
            }

            if (jsonMode && !errorsOnly && ast != null) {
                String json = new ASTJsonExporter(false).export(ast);
                if (pureJsonOutput) {
                    System.out.println(json);
                } else {
                    System.out.println();
                    System.out.println("ESTree JSON");
                    System.out.println("---");
                    System.out.println(json);
                }
            }

            ASTStats.StatsReport statsReport = null;
            if ((statsMode || visualizeMode) && ast != null) {
                statsReport = new ASTStats().analyze(tree, ast);
            }

            if (statsMode && !errorsOnly && statsReport != null) {
                System.out.println();
                statsReport.print(System.out);
            }

            if (visualizeMode && ast != null) {
                Path outPath = customOutPath != null ? customOutPath : ASTVisualizer.defaultOutputPath(filePath);
                try {
                    Path written = new ASTVisualizer().generateHtml(
                            ast,
                            filePath.getFileName().toString(),
                            statsReport,
                            outPath
                    );
                    System.out.println();
                    System.out.printf("AST visualization written to: %s%n", written.toAbsolutePath());
                } catch (IOException ex) {
                    System.err.printf("[IO ERROR] Failed to write AST HTML '%s': %s%n", outPath, ex.getMessage());
                    ok = false;
                }
            }

            if (checkScope && ast != null) {
                ScopeChecker scopeChecker = new ScopeChecker(strictScope);
                scopeChecker.check(ast);
                System.out.println();
                scopeChecker.printErrors(System.out);
                if (scopeChecker.hasErrors()) {
                    ok = false;
                }
            }

            if (lintMode && ast != null) {
                SemanticLinter linter = new SemanticLinter();
                linter.lint(ast);
                System.out.println();
                linter.printErrors(System.out);
                if (linter.hasErrors()) {
                    ok = false;
                }
            }
        }

        return ok;
    }

    private static void printParseTree(ParseTree tree, List<String> ruleNames, PrintStream out) {
        StringBuilder sb = new StringBuilder();
        formatParseTree(tree, ruleNames, 0, sb);
        out.println(sb);
    }

    private static void formatParseTree(
            ParseTree node,
            List<String> ruleNames,
            int depth,
            StringBuilder sb
    ) {
        if (node instanceof ErrorNode errorNode) {
            appendIndent(sb, depth);
            sb.append("(<error> '").append(escapeTokenText(errorNode.getText())).append("')");
            return;
        }

        if (node instanceof TerminalNode terminal) {
            appendIndent(sb, depth);
            Token symbol = terminal.getSymbol();
            if (symbol.getType() == Token.EOF) {
                sb.append("<EOF>");
            } else {
                sb.append(escapeTokenText(symbol.getText()));
            }
            return;
        }

        if (node instanceof RuleContext ruleContext) {
            String ruleHeader = resolveRuleHeader(ruleContext, ruleNames);
            int childCount = ruleContext.getChildCount();

            appendIndent(sb, depth);
            sb.append('(').append(ruleHeader);

            if (childCount == 0) {
                sb.append(')');
                return;
            }

            if (childCount == 1 && ruleContext.getChild(0) instanceof TerminalNode singleTerminal
                    && !(singleTerminal instanceof ErrorNode)) {
                Token symbol = singleTerminal.getSymbol();
                String text = symbol.getType() == Token.EOF
                        ? "<EOF>"
                        : escapeTokenText(symbol.getText());
                sb.append(' ').append(text).append(')');
                return;
            }

            for (int i = 0; i < childCount; i++) {
                sb.append(System.lineSeparator());
                formatParseTree(ruleContext.getChild(i), ruleNames, depth + 1, sb);
            }
            sb.append(')');
        }
    }

    private static String resolveRuleHeader(RuleContext ruleContext, List<String> ruleNames) {
        int ruleIndex = ruleContext.getRuleIndex();
        String ruleName = (ruleIndex >= 0 && ruleIndex < ruleNames.size())
                ? ruleNames.get(ruleIndex)
                : ruleContext.getClass().getSimpleName();

        String simpleName = ruleContext.getClass().getSimpleName();
        if (simpleName.endsWith("Context")) {
            String label = simpleName.substring(0, simpleName.length() - "Context".length());
            if (!label.isEmpty() && !label.equalsIgnoreCase(ruleName)) {
                return ruleName + "#" + label;
            }
        }
        return ruleName;
    }

    private static void appendIndent(StringBuilder sb, int depth) {
        for (int i = 0; i < depth; i++) {
            sb.append("  ");
        }
    }

    private static String escapeTokenText(String text) {
        if (text == null) {
            return "";
        }
        return text
                .replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
    }

    private static void collectTokenErrors(
            List<? extends Token> tokens,
            JSLexer lexer,
            LexerErrorListener errorListener
    ) {
        Deque<Token> openTemplates = new ArrayDeque<>();
        boolean sawUnclosedTemplateToken = false;

        for (Token token : tokens) {
            int type = token.getType();
            int line = token.getLine();
            int col = token.getCharPositionInLine() + 1;
            String text = token.getText();

            switch (type) {
                case JSLexer.TEMPLATE_OPEN -> openTemplates.push(token);
                case JSLexer.TEMPLATE_CLOSE -> {
                    if (!openTemplates.isEmpty()) {
                        openTemplates.pop();
                    }
                }
                case JSLexer.UNCLOSED_STRING -> errorListener.recordError(
                        line, col, "UNCLOSED_STRING", text,
                        "Invalid or unexpected token (Unterminated string literal)"
                );
                case JSLexer.UNCLOSED_COMMENT -> errorListener.recordError(
                        line, col, "UNCLOSED_COMMENT", text,
                        "Unterminated block comment (expected '*/' before EOF)"
                );
                case JSLexer.UNCLOSED_TEMPLATE -> {
                    sawUnclosedTemplateToken = true;
                    Token opener = openTemplates.isEmpty() ? token : openTemplates.pop();
                    errorListener.recordError(
                            opener.getLine(),
                            opener.getCharPositionInLine() + 1,
                            "UNCLOSED_TEMPLATE",
                            text,
                            "Unterminated template literal (expected '`' before EOF)"
                    );
                }
                case JSLexer.UNEXPECTED_CHAR -> errorListener.recordError(
                        line, col, "UNEXPECTED_CHAR", text,
                        String.format("Invalid or unexpected token ('%s')", formatOffendingChar(text))
                );
                default -> {
                }
            }
        }

        if (!sawUnclosedTemplateToken && (lexer._mode != Lexer.DEFAULT_MODE || !openTemplates.isEmpty())) {
            while (!openTemplates.isEmpty()) {
                Token opener = openTemplates.pop();
                errorListener.recordError(
                        opener.getLine(),
                        opener.getCharPositionInLine() + 1,
                        "UNCLOSED_TEMPLATE",
                        opener.getText(),
                        "Unterminated template literal (expected '`' before EOF)."
                );
            }
        }
    }

    private static String formatOffendingChar(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return text
                .replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
    }

    private static void printUsage() {
        System.out.println("Usage: java -cp <out;antlr.jar> compiler.Main [options] <file1.js> [file2.js ...]");
        System.out.println("Options:");
        System.out.println("  --lexer-only    Run lexical analysis only (print token stream & lexical errors)");
        System.out.println("  --parse         Run lexical & syntactic analysis and print error summaries only");
        System.out.println("  --tree          Run parser and print the indented ANTLR Parse Tree");
        System.out.println("  --ast           Build and print the ESTree Abstract Syntax Tree (default when valid)");
        System.out.println("  --json          Export the AST as standard ESTree JSON");
        System.out.println("  --visualize     Generate an offline interactive HTML AST explorer (default: out/<name>.ast.html)");
        System.out.println("  --out <path>    Custom output path for --visualize");
        System.out.println("  --stats         Print Parse Tree vs AST node counts, reduction %, and max depth");
        System.out.println("  --lint          Run safe semantic lint checks (const, return, break/continue, await, yield)");
        System.out.println("  --check-scope   Run semantic scope analysis (undeclared / duplicate bindings)");
        System.out.println("  --strict-scope  Run --check-scope without pre-seeded standard JS globals");
        System.out.println("  --show-ws       Include whitespace (WS) tokens in --lexer-only output");
        System.out.println("  --show-comments Include comment tokens in --lexer-only output");
        System.out.println("  --errors-only   Suppress token table / Parse Tree / AST output and show only errors");
        System.out.println("  -h, --help      Show this help message");
    }
}
