package ast.expr;

import ast.ASTNode;

public class AwaitExpression extends ASTNode {

    private final ASTNode argument;

    public AwaitExpression(ASTNode argument) {
        this.argument = argument;
    }

    public ASTNode getArgument() {
        return argument;
    }

    @Override
    public String prettyPrint(String indent) {
        return "AwaitExpression" + formatField(indent, "argument", argument);
    }
}
