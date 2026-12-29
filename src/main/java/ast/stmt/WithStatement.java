package ast.stmt;

import ast.ASTNode;

public class WithStatement extends ASTNode {

    private final ASTNode object;
    private final ASTNode body;

    public WithStatement(ASTNode object, ASTNode body) {
        this.object = object;
        this.body = body;
    }

    public ASTNode getObject() {
        return object;
    }

    public ASTNode getBody() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return "WithStatement"
                + formatField(indent, "object", object)
                + formatField(indent, "body", body);
    }
}
