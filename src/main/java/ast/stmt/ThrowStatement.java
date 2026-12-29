package ast.stmt;

import ast.ASTNode;

public class ThrowStatement extends ASTNode {

    private final ASTNode argument;

    public ThrowStatement(ASTNode argument) {
        this.argument = argument;
    }

    public ASTNode getArgument() {
        return argument;
    }

    @Override
    public String prettyPrint(String indent) {
        return "ThrowStatement" + formatField(indent, "argument", argument);
    }
}
