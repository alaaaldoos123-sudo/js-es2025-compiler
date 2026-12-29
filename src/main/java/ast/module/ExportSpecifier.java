package ast.module;

import ast.ASTNode;

public class ExportSpecifier extends ASTNode {

    private final ASTNode local;
    private final ASTNode exported;

    public ExportSpecifier(ASTNode local, ASTNode exported) {
        this.local = local;
        this.exported = exported;
    }

    public ASTNode getLocal() {
        return local;
    }

    public ASTNode getExported() {
        return exported;
    }

    @Override
    public String prettyPrint(String indent) {
        return "ExportSpecifier"
                + formatField(indent, "local", local)
                + formatField(indent, "exported", exported);
    }
}
