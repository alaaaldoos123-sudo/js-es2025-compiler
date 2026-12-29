package ast.stmt;

import ast.ASTNode;

public class IfStatement extends ASTNode {

    private final ASTNode test;
    private final ASTNode consequent;
    private final ASTNode alternate;

    public IfStatement(ASTNode test, ASTNode consequent, ASTNode alternate) {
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
        return "IfStatement"
                + formatField(indent, "test", test)
                + formatField(indent, "consequent", consequent)
                + formatField(indent, "alternate", alternate);
    }
}
