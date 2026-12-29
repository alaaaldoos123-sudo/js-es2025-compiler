package ast.expr;

import ast.ASTNode;

public class TemplateElement extends ASTNode {

    private final String raw;
    private final String cooked;
    private final boolean tail;

    public TemplateElement(String raw, String cooked, boolean tail) {
        this.raw = raw;
        this.cooked = cooked;
        this.tail = tail;
    }

    public String getRaw() {
        return raw;
    }

    public String getCooked() {
        return cooked;
    }

    public boolean isTail() {
        return tail;
    }

    @Override
    public String prettyPrint(String indent) {
        String display = raw
                .replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
        return "TemplateElement [\"" + display + "\"" + (tail ? ", tail" : "") + "]";
    }
}
