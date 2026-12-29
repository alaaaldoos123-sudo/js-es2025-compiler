package ast.stmt;

import ast.ASTNode;

public class EmptyStatement extends ASTNode {

    @Override
    public String prettyPrint(String indent) {
        return "EmptyStatement";
    }
}
