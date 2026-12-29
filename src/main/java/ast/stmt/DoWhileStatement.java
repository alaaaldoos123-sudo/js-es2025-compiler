package ast.stmt;

import ast.ASTNode;

public class DoWhileStatement extends ASTNode {

    private final ASTNode body;
    private final ASTNode test;

    public DoWhileStatement(ASTNode body, ASTNode test) {
        this.body = body;
        this.test = test;
    }

    public ASTNode getBody() {
        return body;
    }

    public ASTNode getTest() {
        return test;
    }

    @Override
    public String prettyPrint(String indent) {
        return "DoWhileStatement"
                + formatField(indent, "body", body)
                + formatField(indent, "test", test);
    }
}
