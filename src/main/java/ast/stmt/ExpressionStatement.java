package ast.stmt;

import ast.ASTNode;

public class ExpressionStatement extends ASTNode {

    private final ASTNode expression;

    public ExpressionStatement(ASTNode expression) {
        this.expression = expression;
    }

    public ASTNode getExpression() {
        return expression;
    }

    @Override
    public String prettyPrint(String indent) {
        return "ExpressionStatement" + formatField(indent, "expression", expression);
    }
}
