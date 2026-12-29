package ast.pattern;

import ast.ASTNode;

import java.util.Collections;
import java.util.List;

public class ObjectPattern extends ASTNode {

    private final List<ASTNode> properties;

    public ObjectPattern(List<ASTNode> properties) {
        this.properties = Collections.unmodifiableList(properties);
    }

    public List<ASTNode> getProperties() {
        return properties;
    }

    @Override
    public String prettyPrint(String indent) {
        return "ObjectPattern" + formatList(indent, "properties", properties);
    }
}
