package ast.module;

import ast.ASTNode;

public class ImportSpecifier extends ASTNode {

    private final ASTNode imported;
    private final ASTNode local;

    public ImportSpecifier(ASTNode imported, ASTNode local) {
        this.imported = imported;
        this.local = local;
    }

    public ASTNode getImported() {
        return imported;
    }

    public ASTNode getLocal() {
        return local;
    }

    @Override
    public String prettyPrint(String indent) {
        return "ImportSpecifier"
                + formatField(indent, "imported", imported)
                + formatField(indent, "local", local);
    }
}
