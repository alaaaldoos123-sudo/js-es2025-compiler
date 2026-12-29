package ast.stmt;

import ast.ASTNode;

public class ContinueStatement extends ASTNode {

    private final ASTNode label;

    public ContinueStatement(ASTNode label) {
        this.label = label;
    }

    public ASTNode getLabel() {
        return label;
    }

    @Override
    public String prettyPrint(String indent) {
        return "ContinueStatement" + formatField(indent, "label", label);
    }
}
