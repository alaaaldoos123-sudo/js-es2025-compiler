package ast.decl;

import ast.ASTNode;

import java.util.ArrayList;
import java.util.List;

public class PropertyDefinition extends ASTNode {

    private final ASTNode key;
    private final ASTNode value;
    private final boolean computed;
    private final boolean isStatic;

    public PropertyDefinition(ASTNode key, ASTNode value, boolean computed, boolean isStatic) {
        this.key = key;
        this.value = value;
        this.computed = computed;
        this.isStatic = isStatic;
    }

    public ASTNode getKey() {
        return key;
    }

    public ASTNode getValue() {
        return value;
    }

    public boolean isComputed() {
        return computed;
    }

    public boolean isStatic() {
        return isStatic;
    }

    @Override
    public String prettyPrint(String indent) {
        StringBuilder header = new StringBuilder("PropertyDefinition");
        List<String> tags = new ArrayList<>();
        if (isStatic) {
            tags.add("static");
        }
        if (computed) {
            tags.add("computed");
        }
        if (!tags.isEmpty()) {
            header.append(" [").append(String.join(", ", tags)).append("]");
        }
        return header
                + formatField(indent, "key", key)
                + formatField(indent, "value", value);
    }
}
