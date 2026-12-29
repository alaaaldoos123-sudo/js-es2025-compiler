package ast.module;

import ast.ASTNode;

public class ImportDefaultSpecifier extends ASTNode {

    private final ASTNode local;

    public ImportDefaultSpecifier(ASTNode local) {
        this.local = local;
    }

    public ASTNode getLocal() {
        return local;
    }

    @Override
    public String prettyPrint(String indent) {
        return "ImportDefaultSpecifier" + formatField(indent, "local", local);
    }
}
