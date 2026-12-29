package ast.expr;

import ast.ASTNode;

import java.util.Collections;
import java.util.List;

public class SequenceExpression extends ASTNode {

    private final List<ASTNode> expressions;

    public SequenceExpression(List<ASTNode> expressions) {
        this.expressions = Collections.unmodifiableList(expressions);
    }

    public List<ASTNode> getExpressions() {
        return expressions;
    }

    @Override
    public String prettyPrint(String indent) {
        return "SequenceExpression" + formatList(indent, "expressions", expressions);
    }
}
