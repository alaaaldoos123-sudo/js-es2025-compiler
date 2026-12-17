package compiler;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Collects and formats lexical errors with exact 1-based (Line, Column) coordinates.
 * Handles both ANTLR recognition callbacks and explicit error tokens emitted by JSLexer.
 */
public class LexerErrorListener extends BaseErrorListener {

    /**
     * Immutable representation of a single lexical error.
     */
    public record LexicalError(
            int line,
            int column,
            String errorType,
            String offendingText,
            String message
    ) {
        /**
         * Formats this error in the specification's output format.
         */
        public String format() {
            return String.format("Error at %d, %d : %s", line, column, message);
        }
    }

    private final List<LexicalError> errors = new ArrayList<>();

    @Override
    public void syntaxError(
            Recognizer<?, ?> recognizer,
            Object offendingSymbol,
            int line,
            int charPositionInLine,
            String msg,
            RecognitionException e
    ) {
        recordError(line, charPositionInLine + 1, "SYNTAX_ERROR", "", msg);
    }

    /**
     * Records a lexical error at 1-based line and column coordinates.
     */
    public void recordError(int line, int column, String errorType, String offendingText, String message) {
        errors.add(new LexicalError(line, column, errorType, offendingText, message));
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    public int getErrorCount() {
        return errors.size();
    }

    public List<LexicalError> getErrors() {
        return Collections.unmodifiableList(errors);
    }

    /**
     * Always prints the lexical error count header and any recorded errors to the target stream.
     */
    public void printErrors(PrintStream out) {
        out.printf("Lexical Errors: %d%n", errors.size());
        for (LexicalError error : errors) {
            out.println(error.format());
        }
    }
}
