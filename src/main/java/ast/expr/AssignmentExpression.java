package ast.expr;

import ast.ASTNode;

public class AssignmentExpression extends ASTNode {

    private final String operator;
    private final ASTNode left;
    private final ASTNode right;

    public AssignmentExpression(String operator, ASTNode left, ASTNode right) {
        this.operator = operator;
        this.left = left;
        this.right = right;
    }

    public String getOperator() {
        return operator;
    }

    public ASTNode getLeft() {
        return left;
    }

    public ASTNode getRight() {
        return right;
    }

    @Override
    public String prettyPrint(String indent) {
        return "AssignmentExpression [" + operator + "]"
                + formatField(indent, "left", left)
                + formatField(indent, "right", right);
    }
}
