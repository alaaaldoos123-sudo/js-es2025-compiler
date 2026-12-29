package ast.expr;

import ast.ASTNode;

import java.util.Collections;
import java.util.List;

public class ArrowFunctionExpression extends ASTNode {

    private final List<ASTNode> params;
    private final ASTNode body;
    private final boolean async;
    private final boolean expression;

    public ArrowFunctionExpression(List<ASTNode> params, ASTNode body, boolean async, boolean expression) {
        this.params = Collections.unmodifiableList(params);
        this.body = body;
        this.async = async;
        this.expression = expression;
    }

    public List<ASTNode> getParams() {
        return params;
    }

    public ASTNode getBody() {
        return body;
    }

    public boolean isAsync() {
        return async;
    }

    public boolean isExpression() {
        return expression;
    }

    @Override
    public String prettyPrint(String indent) {
        String header = async ? "ArrowFunctionExpression [async]" : "ArrowFunctionExpression";
        return header
                + formatProperty(indent, "async", String.valueOf(async))
                + formatProperty(indent, "expression", String.valueOf(expression))
                + formatList(indent, "params", params)
                + formatField(indent, "body", body);
    }
}
