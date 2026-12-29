package ast.expr;

import ast.ASTNode;

public class MetaProperty extends ASTNode {

    private final ASTNode meta;
    private final ASTNode property;

    public MetaProperty(ASTNode meta, ASTNode property) {
        this.meta = meta;
        this.property = property;
    }

    public ASTNode getMeta() {
        return meta;
    }

    public ASTNode getProperty() {
        return property;
    }

    @Override
    public String prettyPrint(String indent) {
        return "MetaProperty"
                + formatField(indent, "meta", meta)
                + formatField(indent, "property", property);
    }
}
