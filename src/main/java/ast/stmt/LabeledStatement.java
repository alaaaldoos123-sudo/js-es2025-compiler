package ast.stmt;

import ast.ASTNode;

public class LabeledStatement extends ASTNode {

    private final ASTNode label;
    private final ASTNode body;

    public LabeledStatement(ASTNode label, ASTNode body) {
        this.label = label;
        this.body = body;
    }

    public ASTNode getLabel() {
        return label;
    }

    public ASTNode getBody() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return "LabeledStatement"
                + formatField(indent, "label", label)
                + formatField(indent, "body", body);
    }
}
