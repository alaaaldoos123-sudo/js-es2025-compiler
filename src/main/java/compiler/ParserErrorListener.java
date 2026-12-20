package compiler;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.Token;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Collects and formats syntactic errors with exact 1-based (Line, Column) coordinates.
 * Rewrites ANTLR4's default messages into clear, human-readable diagnostics.
 */
public class ParserErrorListener extends BaseErrorListener {

    private static final Pattern MISSING_PATTERN =
            Pattern.compile("^missing (.+) at (.+)$");
    private static final Pattern MISMATCHED_PATTERN =
            Pattern.compile("^mismatched input (.+) expecting (.+)$");
    private static final Pattern EXTRANEOUS_PATTERN =
            Pattern.compile("^extraneous input (.+) expecting (.+)$");
    private static final Pattern NO_VIABLE_PATTERN =
            Pattern.compile("^no viable alternative at input (.+)$");
    private static final int MAX_EXPECTED_SET_ITEMS = 6;

    /**
     * Immutable representation of a single syntax error.
     */
    public record SyntaxError(
            int line,
            int column,
            String offendingToken,
            String message
    ) {
        /**
         * Formats this error in the specification's output format.
         */
        public String format() {
            return String.format("Error at %d, %d : %s", line, column, message);
        }
    }

    private final List<SyntaxError> errors = new ArrayList<>();

    @Override
    public void syntaxError(
            Recognizer<?, ?> recognizer,
            Object offendingSymbol,
            int line,
            int charPositionInLine,
            String msg,
            RecognitionException e
    ) {
        String offending = formatOffendingSymbol(offendingSymbol);
        String readable = toReadableMessage(msg, offending);
        errors.add(new SyntaxError(line, charPositionInLine + 1, offending, readable));
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    public int getErrorCount() {
        return errors.size();
    }

    public List<SyntaxError> getErrors() {
        return Collections.unmodifiableList(errors);
    }

    /**
     * Always prints the syntax error count header and any recorded errors to the target stream.
     */
    public void printErrors(PrintStream out) {
        out.printf("Syntax Errors: %d%n", errors.size());
        for (SyntaxError error : errors) {
            out.println(error.format());
        }
    }

    private static String formatOffendingSymbol(Object offendingSymbol) {
        if (offendingSymbol instanceof Token token) {
            if (token.getType() == Token.EOF) {
                return "end of file";
            }
            return escapeText(token.getText());
        }
        return "";
    }

    private static String toReadableMessage(String rawMsg, String offending) {
        if (rawMsg == null || rawMsg.isBlank()) {
            return offending.isEmpty()
                    ? "Unexpected syntax error"
                    : String.format("Unexpected token '%s'", offending);
        }

        String sanitized = escapeText(rawMsg.trim());

        Matcher missingMatcher = MISSING_PATTERN.matcher(sanitized);
        if (missingMatcher.matches()) {
            String missing = formatExpected(missingMatcher.group(1));
            String at = formatFound(missingMatcher.group(2), offending);
            return String.format("Missing %s before %s", missing, at);
        }

        Matcher mismatchedMatcher = MISMATCHED_PATTERN.matcher(sanitized);
        if (mismatchedMatcher.matches()) {
            String found = formatFound(mismatchedMatcher.group(1), offending);
            String expected = formatExpected(mismatchedMatcher.group(2));
            return String.format("Unexpected %s (expected %s)", found, expected);
        }

        Matcher extraneousMatcher = EXTRANEOUS_PATTERN.matcher(sanitized);
        if (extraneousMatcher.matches()) {
            String found = formatFound(extraneousMatcher.group(1), offending);
            String expected = formatExpected(extraneousMatcher.group(2));
            return String.format("Unexpected extra %s (expected %s)", found, expected);
        }

        Matcher noViableMatcher = NO_VIABLE_PATTERN.matcher(sanitized);
        if (noViableMatcher.matches()) {
            String near = formatFound(noViableMatcher.group(1), offending);
            return String.format("Invalid syntax near %s", near);
        }

        String replaced = sanitized.replace("<EOF>", "end of file");
        return Character.toUpperCase(replaced.charAt(0)) + replaced.substring(1);
    }

    private static String formatFound(String rawFound, String offending) {
        String trimmed = rawFound.trim();
        if (trimmed.equals("<EOF>") || trimmed.equals("'<EOF>'")) {
            return "end of file";
        }
        if (trimmed.contains("<EOF>")) {
            return trimmed.replace("<EOF>", "end of file");
        }
        if (trimmed.isEmpty() && !offending.isEmpty()) {
            return offending.equals("end of file") ? offending : "'" + offending + "'";
        }
        return trimmed;
    }

    private static String formatExpected(String rawExpected) {
        String trimmed = rawExpected.trim();
        if (trimmed.equals("<EOF>")) {
            return "end of file";
        }
        if (trimmed.startsWith("{") && trimmed.endsWith("}")) {
            String inner = trimmed.substring(1, trimmed.length() - 1).trim();
            List<String> items = splitTopLevelCommas(inner);
            if (items.size() > MAX_EXPECTED_SET_ITEMS) {
                String preview = String.join(", ", items.subList(0, MAX_EXPECTED_SET_ITEMS));
                return "one of {" + preview + ", ...}";
            }
            return "one of {" + inner.replace("<EOF>", "end of file") + "}";
        }
        return trimmed.replace("<EOF>", "end of file");
    }

    private static List<String> splitTopLevelCommas(String text) {
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inSingleQuote = false;

        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch == '\'' && (i == 0 || text.charAt(i - 1) != '\\')) {
                inSingleQuote = !inSingleQuote;
                current.append(ch);
            } else if (ch == ',' && !inSingleQuote) {
                String part = current.toString().trim();
                if (!part.isEmpty()) {
                    parts.add(part);
                }
                current.setLength(0);
            } else {
                current.append(ch);
            }
        }

        String tail = current.toString().trim();
        if (!tail.isEmpty()) {
            parts.add(tail);
        }
        return parts;
    }

    private static String escapeText(String text) {
        if (text == null) {
            return "";
        }
        return text
                .replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
    }
}
