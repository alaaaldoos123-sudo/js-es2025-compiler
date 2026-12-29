package ast.module;

import ast.ASTNode;

public class ExportDefaultDeclaration extends ASTNode {

    private final ASTNode declaration;

    public ExportDefaultDeclaration(ASTNode declaration) {
        this.declaration = declaration;
    }

    public ASTNode getDeclaration() {
        return declaration;
    }

    @Override
    public String prettyPrint(String indent) {
        return "ExportDefaultDeclaration" + formatField(indent, "declaration", declaration);
    }
}
