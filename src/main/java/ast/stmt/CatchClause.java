package ast.stmt;

import ast.ASTNode;

public class CatchClause extends ASTNode {

    private final ASTNode param;
    private final ASTNode body;

    public CatchClause(ASTNode param, ASTNode body) {
        this.param = param;
        this.body = body;
    }

    public ASTNode getParam() {
        return param;
    }

    public ASTNode getBody() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return "CatchClause"
                + formatField(indent, "param", param)
                + formatField(indent, "body", body);
    }
}
