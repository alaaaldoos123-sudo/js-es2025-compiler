package ast.pattern;

import ast.ASTNode;

public class AssignmentPattern extends ASTNode {

    private final ASTNode left;
    private final ASTNode right;

    public AssignmentPattern(ASTNode left, ASTNode right) {
        this.left = left;
        this.right = right;
    }

    public ASTNode getLeft() {
        return left;
    }

    public ASTNode getRight() {
        return right;
    }

    @Override
    public String prettyPrint(String indent) {
        return "AssignmentPattern"
                + formatField(indent, "left", left)
                + formatField(indent, "right", right);
    }
}
