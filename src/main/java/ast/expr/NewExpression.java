package ast.expr;

import ast.ASTNode;

import java.util.Collections;
import java.util.List;

public class NewExpression extends ASTNode {

    private final ASTNode callee;
    private final List<ASTNode> arguments;

    public NewExpression(ASTNode callee, List<ASTNode> arguments) {
        this.callee = callee;
        this.arguments = Collections.unmodifiableList(arguments);
    }

    public ASTNode getCallee() {
        return callee;
    }

    public List<ASTNode> getArguments() {
        return arguments;
    }

    @Override
    public String prettyPrint(String indent) {
        return "NewExpression"
                + formatField(indent, "callee", callee)
                + formatList(indent, "arguments", arguments);
    }
}
