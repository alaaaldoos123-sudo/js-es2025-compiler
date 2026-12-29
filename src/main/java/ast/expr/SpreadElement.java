package ast.expr;

import ast.ASTNode;

public class SpreadElement extends ASTNode {

    private final ASTNode argument;

    public SpreadElement(ASTNode argument) {
        this.argument = argument;
    }

    public ASTNode getArgument() {
        return argument;
    }

    @Override
    public String prettyPrint(String indent) {
        return "SpreadElement" + formatField(indent, "argument", argument);
    }
}
