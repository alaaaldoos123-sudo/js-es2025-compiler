package ast.expr;

import ast.ASTNode;

public class YieldExpression extends ASTNode {

    private final ASTNode argument;
    private final boolean delegate;

    public YieldExpression(ASTNode argument, boolean delegate) {
        this.argument = argument;
        this.delegate = delegate;
    }

    public ASTNode getArgument() {
        return argument;
    }

    public boolean isDelegate() {
        return delegate;
    }

    @Override
    public String prettyPrint(String indent) {
        String header = delegate ? "YieldExpression [delegate]" : "YieldExpression";
        return header + formatField(indent, "argument", argument);
    }
}
