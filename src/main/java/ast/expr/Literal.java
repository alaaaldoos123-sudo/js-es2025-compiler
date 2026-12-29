package ast.expr;

import ast.ASTNode;

public class Literal extends ASTNode {

    private final Object value;
    private final String raw;

    public Literal(Object value, String raw) {
        this.value = value;
        this.raw = raw;
    }

    public Object getValue() {
        return value;
    }

    public String getRaw() {
        return raw;
    }

    @Override
    public String prettyPrint(String indent) {
        return "Literal [" + escapeDisplay(raw) + "]";
    }

    private static String escapeDisplay(String text) {
        if (text == null) {
            return "null";
        }
        return text
                .replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
    }
}
