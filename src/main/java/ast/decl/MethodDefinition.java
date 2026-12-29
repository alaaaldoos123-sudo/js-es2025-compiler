package ast.decl;

import ast.ASTNode;

import java.util.ArrayList;
import java.util.List;

public class MethodDefinition extends ASTNode {

    private final ASTNode key;
    private final ASTNode value;
    private final String kind;
    private final boolean computed;
    private final boolean isStatic;

    public MethodDefinition(ASTNode key, ASTNode value, String kind, boolean computed, boolean isStatic) {
        this.key = key;
        this.value = value;
        this.kind = kind;
        this.computed = computed;
        this.isStatic = isStatic;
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

    public boolean isComputed() {
        return computed;
    }

    public boolean isStatic() {
        return isStatic;
    }

    @Override
    public String prettyPrint(String indent) {
        List<String> tags = new ArrayList<>();
        if (isStatic) {
            tags.add("static");
        }
        tags.add(kind);
        if (computed) {
            tags.add("computed");
        }
        return "MethodDefinition [" + String.join(", ", tags) + "]"
                + formatField(indent, "key", key)
                + formatField(indent, "value", value);
    }
}
