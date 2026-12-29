package ast.expr;

import ast.ASTNode;

public class UpdateExpression extends ASTNode {

    private final String operator;
    private final ASTNode argument;
    private final boolean prefix;

    public UpdateExpression(String operator, ASTNode argument, boolean prefix) {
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
        return "UpdateExpression [" + operator + ", " + (prefix ? "prefix" : "postfix") + "]"
                + formatField(indent, "argument", argument);
    }
}
