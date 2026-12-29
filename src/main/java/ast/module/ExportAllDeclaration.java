package ast.module;

import ast.ASTNode;

public class ExportAllDeclaration extends ASTNode {

    private final ASTNode exported;
    private final ASTNode source;

    public ExportAllDeclaration(ASTNode exported, ASTNode source) {
        this.exported = exported;
        this.source = source;
    }

    public ASTNode getExported() {
        return exported;
    }

    public ASTNode getSource() {
        return source;
    }

    @Override
    public String prettyPrint(String indent) {
        return "ExportAllDeclaration"
                + formatField(indent, "exported", exported)
                + formatField(indent, "source", source);
    }
}
