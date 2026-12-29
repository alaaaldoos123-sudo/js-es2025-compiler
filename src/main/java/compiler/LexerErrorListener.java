package compiler;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LexerErrorListener extends BaseErrorListener {

    public record LexicalError(
            int line,
            int column,
            String errorType,
            String offendingText,
            String message
    ) {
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

    public void printErrors(PrintStream out) {
        out.printf("Lexical Errors: %d%n", errors.size());
        for (LexicalError error : errors) {
            out.println(error.format());
        }
    }
}
