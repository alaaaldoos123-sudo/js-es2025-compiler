package compiler;

import generated.JSLexer;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.Token;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * CLI driver for the ECMAScript 2025 Lexical Analyzer (Phase 1).
 */
public class Main {

    public static void main(String[] args) {
        boolean showWhitespace = false;
        boolean errorsOnly = false;
        List<Path> inputFiles = new ArrayList<>();

        for (String arg : args) {
            switch (arg) {
                case "-h", "--help" -> {
                    printUsage();
                    System.exit(0);
                }
                case "--show-ws" -> showWhitespace = true;
                case "--errors-only" -> errorsOnly = true;
                default -> inputFiles.add(Path.of(arg));
            }
        }

        if (inputFiles.isEmpty()) {
            printUsage();
            System.exit(1);
        }

        boolean allSucceeded = true;
        for (int i = 0; i < inputFiles.size(); i++) {
            if (i > 0) {
                System.out.println();
            }
            if (!analyzeFile(inputFiles.get(i), inputFiles.size() > 1, showWhitespace, errorsOnly)) {
                allSucceeded = false;
            }
        }

        System.exit(allSucceeded ? 0 : 1);
    }

    private static boolean analyzeFile(
            Path filePath,
            boolean printHeader,
            boolean showWhitespace,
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
        LexerErrorListener errorListener = new LexerErrorListener();
        lexer.removeErrorListeners();
        lexer.addErrorListener(errorListener);

        List<? extends Token> tokens = lexer.getAllTokens();
        collectTokenErrors(tokens, lexer, errorListener);

        if (printHeader) {
            System.out.printf("File: %s%n", filePath);
        }
        if (!errorsOnly) {
            TokenFormatter formatter = new TokenFormatter(lexer.getVocabulary(), showWhitespace);
            formatter.printTokens(tokens, System.out);
            System.out.println();
        }

        errorListener.printErrors(System.out);
        return !errorListener.hasErrors();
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
                    // Valid token
                }
            }
        }

        // Catch edge case where template opened (` or `${expr}`) ends immediately at EOF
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
        System.out.println("  --show-ws       Include whitespace (WS) tokens in the output table");
        System.out.println("  --errors-only   Suppress the token stream table and show only errors");
        System.out.println("  -h, --help      Show this help message");
    }
}
