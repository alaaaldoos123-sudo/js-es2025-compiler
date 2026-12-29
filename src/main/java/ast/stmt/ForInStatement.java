package ast.stmt;

import ast.ASTNode;

public class ForInStatement extends ASTNode {

    private final ASTNode left;
    private final ASTNode right;
    private final ASTNode body;

    public ForInStatement(ASTNode left, ASTNode right, ASTNode body) {
        this.left = left;
        this.right = right;
        this.body = body;
    }

    public ASTNode getLeft() {
        return left;
    }

    public ASTNode getRight() {
        return right;
    }

    public ASTNode getBody() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return "ForInStatement"
                + formatField(indent, "left", left)
                + formatField(indent, "right", right)
                + formatField(indent, "body", body);
    }
}
