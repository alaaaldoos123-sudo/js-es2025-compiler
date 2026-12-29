package ast.stmt;

import ast.ASTNode;

public class BreakStatement extends ASTNode {

    private final ASTNode label;

    public BreakStatement(ASTNode label) {
        this.label = label;
    }

    public ASTNode getLabel() {
        return label;
    }

    @Override
    public String prettyPrint(String indent) {
        return "BreakStatement" + formatField(indent, "label", label);
    }
}
