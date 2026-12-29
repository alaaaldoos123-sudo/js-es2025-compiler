package ast.stmt;

import ast.ASTNode;

public class ForOfStatement extends ASTNode {

    private final ASTNode left;
    private final ASTNode right;
    private final ASTNode body;
    private final boolean isAwait;

    public ForOfStatement(ASTNode left, ASTNode right, ASTNode body, boolean isAwait) {
        this.left = left;
        this.right = right;
        this.body = body;
        this.isAwait = isAwait;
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

    public boolean isAwait() {
        return isAwait;
    }

    @Override
    public String prettyPrint(String indent) {
        String header = isAwait ? "ForOfStatement [await]" : "ForOfStatement";
        return header
                + formatField(indent, "left", left)
                + formatField(indent, "right", right)
                + formatField(indent, "body", body);
    }
}
