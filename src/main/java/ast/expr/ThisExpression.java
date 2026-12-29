package ast.expr;

import ast.ASTNode;

public class ThisExpression extends ASTNode {

    @Override
    public String prettyPrint(String indent) {
        return "ThisExpression";
    }
}
