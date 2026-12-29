package ast.expr;

import ast.ASTNode;

public class UnaryExpression extends ASTNode {

    private final String operator;
    private final ASTNode argument;
    private final boolean prefix;

    public UnaryExpression(String operator, ASTNode argument, boolean prefix) {
        this.operator = operator;
        this.argument = argument;
        this.prefix = prefix;
    }

    public String getOperator() {
        return operator;
    }

    public ASTNode getArgument() {
        return argument;
    }

    public boolean isPrefix() {
        return prefix;
    }

    @Override
    public String prettyPrint(String indent) {
        return "UnaryExpression [" + operator + "]"
                + formatProperty(indent, "prefix", String.valueOf(prefix))
                + formatField(indent, "argument", argument);
    }
}
