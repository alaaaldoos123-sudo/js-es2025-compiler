package ast.expr;

import ast.ASTNode;

public class ConditionalExpression extends ASTNode {

    private final ASTNode test;
    private final ASTNode consequent;
    private final ASTNode alternate;

    public ConditionalExpression(ASTNode test, ASTNode consequent, ASTNode alternate) {
        this.test = test;
        this.consequent = consequent;
        this.alternate = alternate;
    }

    public ASTNode getTest() {
        return test;
    }

    public ASTNode getConsequent() {
        return consequent;
    }

    public ASTNode getAlternate() {
        return alternate;
    }

    @Override
    public String prettyPrint(String indent) {
        return "ConditionalExpression"
                + formatField(indent, "test", test)
                + formatField(indent, "consequent", consequent)
                + formatField(indent, "alternate", alternate);
    }
}
