package ast.stmt;

import ast.ASTNode;

public class ReturnStatement extends ASTNode {

    private final ASTNode argument;

    public ReturnStatement(ASTNode argument) {
        this.argument = argument;
    }

    public ASTNode getArgument() {
        return argument;
    }

    @Override
    public String prettyPrint(String indent) {
        return "ReturnStatement" + formatField(indent, "argument", argument);
    }
}
