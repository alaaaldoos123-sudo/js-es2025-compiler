package ast.expr;

import ast.ASTNode;

import java.util.Collections;
import java.util.List;

public class TemplateLiteral extends ASTNode {

    private final List<ASTNode> quasis;
    private final List<ASTNode> expressions;

    public TemplateLiteral(List<ASTNode> quasis, List<ASTNode> expressions) {
        this.quasis = Collections.unmodifiableList(quasis);
        this.expressions = Collections.unmodifiableList(expressions);
    }

    public List<ASTNode> getQuasis() {
        return quasis;
    }

    public List<ASTNode> getExpressions() {
        return expressions;
    }

    @Override
    public String prettyPrint(String indent) {
        return "TemplateLiteral"
                + formatList(indent, "quasis", quasis)
                + formatList(indent, "expressions", expressions);
    }
}
