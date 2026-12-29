package ast.expr;

import ast.ASTNode;

public class Identifier extends ASTNode {

    private final String name;

    public Identifier(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public String prettyPrint(String indent) {
        return "Identifier [" + name + "]";
    }
}
