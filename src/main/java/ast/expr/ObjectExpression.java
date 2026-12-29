package ast.expr;

import ast.ASTNode;

import java.util.Collections;
import java.util.List;

public class ObjectExpression extends ASTNode {

    private final List<ASTNode> properties;

    public ObjectExpression(List<ASTNode> properties) {
        this.properties = Collections.unmodifiableList(properties);
    }

    public List<ASTNode> getProperties() {
        return properties;
    }

    @Override
    public String prettyPrint(String indent) {
        return "ObjectExpression" + formatList(indent, "properties", properties);
    }
}
