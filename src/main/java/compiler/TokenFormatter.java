package compiler;

import generated.JSLexer;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.Vocabulary;

import java.io.PrintStream;
import java.util.List;
import java.util.Set;

/**
 * Formats the Phase 1 token stream using the specification's output template.
 * Prints DEFAULT-channel tokens while filtering out whitespace and comments by default.
 */
public class TokenFormatter {

    private static final Set<Integer> ERROR_TOKEN_TYPES = Set.of(
            JSLexer.UNCLOSED_STRING,
            JSLexer.UNCLOSED_COMMENT,
            JSLexer.UNCLOSED_TEMPLATE,
            JSLexer.UNEXPECTED_CHAR
    );

    private static final Set<Integer> COMMENT_TOKEN_TYPES = Set.of(
            JSLexer.SINGLE_LINE_COMMENT,
            JSLexer.MULTI_LINE_COMMENT
    );

    private final Vocabulary vocabulary;
    private final boolean includeWhitespace;
    private final boolean includeComments;

    public TokenFormatter(Vocabulary vocabulary) {
        this(vocabulary, false, false);
    }

    public TokenFormatter(Vocabulary vocabulary, boolean includeWhitespace) {
        this(vocabulary, includeWhitespace, false);
    }

    public TokenFormatter(Vocabulary vocabulary, boolean includeWhitespace, boolean includeComments) {
        this.vocabulary = vocabulary;
        this.includeWhitespace = includeWhitespace;
        this.includeComments = includeComments;
    }

    /**
     * Prints all valid tokens in the required single-line format to the target stream.
     */
    public void printTokens(List<? extends Token> tokens, PrintStream out) {
        out.println("Tokens Found");
        out.println("---");

        for (Token token : tokens) {
            int type = token.getType();
            if (type == Token.EOF) {
                continue;
            }
            if (!includeWhitespace && type == JSLexer.WS) {
                continue;
            }
            if (!includeComments && COMMENT_TOKEN_TYPES.contains(type)) {
                continue;
            }
            if (ERROR_TOKEN_TYPES.contains(type)) {
                continue;
            }

            String lexeme = escapeLexeme(token.getText());
            String tokenName = resolveTokenName(type);
            int line = token.getLine();
            int column = token.getCharPositionInLine() + 1;

            out.printf("Text: %s   Type: %s   (%d, %d)%n", lexeme, tokenName, line, column);
        }
    }

    private String resolveTokenName(int tokenType) {
        String symbolic = vocabulary.getSymbolicName(tokenType);
        return symbolic != null ? symbolic : vocabulary.getDisplayName(tokenType);
    }

    private static String escapeLexeme(String text) {
        if (text == null) {
            return "";
        }
        return text
                .replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
    }
}
