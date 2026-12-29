package ast.expr;

import ast.ASTNode;

import java.util.ArrayList;
import java.util.List;

public class Property extends ASTNode {

    private final ASTNode key;
    private final ASTNode value;
    private final String kind;
    private final boolean method;
    private final boolean shorthand;
    private final boolean computed;

    public Property(ASTNode key, ASTNode value, String kind, boolean method, boolean shorthand, boolean computed) {
        this.key = key;
        this.value = value;
        this.kind = kind;
        this.method = method;
        this.shorthand = shorthand;
        this.computed = computed;
    }

    public ASTNode getKey() {
        return key;
    }

    public ASTNode getValue() {
        return value;
    }

    public String getKind() {
        return kind;
    }

    public boolean isMethod() {
        return method;
    }

    public boolean isShorthand() {
        return shorthand;
    }

    public boolean isComputed() {
        return computed;
    }

    @Override
    public String prettyPrint(String indent) {
        List<String> tags = new ArrayList<>();
        tags.add(kind);
        if (method) {
            tags.add("method");
        }
        if (shorthand) {
            tags.add("shorthand");
        }
        if (computed) {
            tags.add("computed");
        }
        return "Property [" + String.join(", ", tags) + "]"
                + formatField(indent, "key", key)
                + formatField(indent, "value", value);
    }
}
