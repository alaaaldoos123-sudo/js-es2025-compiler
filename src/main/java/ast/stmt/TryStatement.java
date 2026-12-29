package ast.stmt;

import ast.ASTNode;

public class TryStatement extends ASTNode {

    private final ASTNode block;
    private final ASTNode handler;
    private final ASTNode finalizer;

    public TryStatement(ASTNode block, ASTNode handler, ASTNode finalizer) {
        this.block = block;
        this.handler = handler;
        this.finalizer = finalizer;
    }

    public ASTNode getBlock() {
        return block;
    }

    public ASTNode getHandler() {
        return handler;
    }

    public ASTNode getFinalizer() {
        return finalizer;
    }

    @Override
    public String prettyPrint(String indent) {
        return "TryStatement"
                + formatField(indent, "block", block)
                + formatField(indent, "handler", handler)
                + formatField(indent, "finalizer", finalizer);
    }
}
