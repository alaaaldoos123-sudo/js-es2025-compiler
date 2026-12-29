package ast.stmt;

import ast.ASTNode;

public class ForStatement extends ASTNode {

    private final ASTNode init;
    private final ASTNode test;
    private final ASTNode update;
    private final ASTNode body;

    public ForStatement(ASTNode init, ASTNode test, ASTNode update, ASTNode body) {
        this.init = init;
        this.test = test;
        this.update = update;
        this.body = body;
    }

    public ASTNode getInit() {
        return init;
    }

    public ASTNode getTest() {
        return test;
    }

    public ASTNode getUpdate() {
        return update;
    }

    public ASTNode getBody() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return "ForStatement"
                + formatField(indent, "init", init)
                + formatField(indent, "test", test)
                + formatField(indent, "update", update)
                + formatField(indent, "body", body);
    }
}
