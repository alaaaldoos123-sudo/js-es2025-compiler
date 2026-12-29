package ast.expr;

import ast.ASTNode;

public class MemberExpression extends ASTNode {

    private final ASTNode object;
    private final ASTNode property;
    private final boolean computed;
    private final boolean optional;

    public MemberExpression(ASTNode object, ASTNode property, boolean computed, boolean optional) {
        this.object = object;
        this.property = property;
        this.computed = computed;
        this.optional = optional;
    }

    public ASTNode getObject() {
        return object;
    }

    public ASTNode getProperty() {
        return property;
    }

    public boolean isComputed() {
        return computed;
    }

    public boolean isOptional() {
        return optional;
    }

    @Override
    public String prettyPrint(String indent) {
        String header = optional ? "MemberExpression [optional]" : "MemberExpression";
        return header
                + formatField(indent, "object", object)
                + formatField(indent, "property", property)
                + formatProperty(indent, "computed", String.valueOf(computed));
    }
}
