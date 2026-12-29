package ast.decl;

import ast.ASTNode;

public class ClassDeclaration extends ASTNode {

    private final ASTNode id;
    private final ASTNode superClass;
    private final ASTNode body;

    public ClassDeclaration(ASTNode id, ASTNode superClass, ASTNode body) {
        this.id = id;
        this.superClass = superClass;
        this.body = body;
    }

    public ASTNode getId() {
        return id;
    }

    public ASTNode getSuperClass() {
        return superClass;
    }

    public ASTNode getBody() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return "ClassDeclaration"
                + formatField(indent, "id", id)
                + formatField(indent, "superClass", superClass)
                + formatField(indent, "body", body);
    }
}
