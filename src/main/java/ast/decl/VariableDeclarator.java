package ast.decl;

import ast.ASTNode;

public class VariableDeclarator extends ASTNode {

    private final ASTNode id;
    private final ASTNode init;

    public VariableDeclarator(ASTNode id, ASTNode init) {
        this.id = id;
        this.init = init;
    }

    public ASTNode getId() {
        return id;
    }

    public ASTNode getInit() {
        return init;
    }

    @Override
    public String prettyPrint(String indent) {
        return "VariableDeclarator"
                + formatField(indent, "id", id)
                + formatField(indent, "init", init);
    }
}
