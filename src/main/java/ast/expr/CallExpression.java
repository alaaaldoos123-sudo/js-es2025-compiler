package ast.expr;

import ast.ASTNode;

import java.util.Collections;
import java.util.List;

public class CallExpression extends ASTNode {

    private final ASTNode callee;
    private final List<ASTNode> arguments;
    private final boolean optional;

    public CallExpression(ASTNode callee, List<ASTNode> arguments, boolean optional) {
        this.callee = callee;
        this.arguments = Collections.unmodifiableList(arguments);
        this.optional = optional;
    }

    public ASTNode getCallee() {
        return callee;
    }

    public List<ASTNode> getArguments() {
        return arguments;
    }

    public boolean isOptional() {
        return optional;
    }

    @Override
    public String prettyPrint(String indent) {
        String header = optional ? "CallExpression [optional]" : "CallExpression";
        return header
                + formatField(indent, "callee", callee)
                + formatList(indent, "arguments", arguments);
    }
}
