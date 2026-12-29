package ast.expr;

import ast.ASTNode;

public class PrivateIdentifier extends ASTNode {

    private final String name;

    public PrivateIdentifier(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public String prettyPrint(String indent) {
        return "PrivateIdentifier [#" + name + "]";
    }
}
