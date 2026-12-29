package ast.stmt;

import ast.ASTNode;

public class WhileStatement extends ASTNode {

    private final ASTNode test;
    private final ASTNode body;

    public WhileStatement(ASTNode test, ASTNode body) {
        this.test = test;
        this.body = body;
    }

    public ASTNode getTest() {
        return test;
    }

    public ASTNode getBody() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return "WhileStatement"
                + formatField(indent, "test", test)
                + formatField(indent, "body", body);
    }
}
