package ast.pattern;

import ast.ASTNode;

public class RestElement extends ASTNode {

    private final ASTNode argument;

    public RestElement(ASTNode argument) {
        this.argument = argument;
    }

    public ASTNode getArgument() {
        return argument;
    }

    @Override
    public String prettyPrint(String indent) {
        return "RestElement" + formatField(indent, "argument", argument);
    }
}
