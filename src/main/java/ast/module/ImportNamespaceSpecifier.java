package ast.module;

import ast.ASTNode;

public class ImportNamespaceSpecifier extends ASTNode {

    private final ASTNode local;

    public ImportNamespaceSpecifier(ASTNode local) {
        this.local = local;
    }

    public ASTNode getLocal() {
        return local;
    }

    @Override
    public String prettyPrint(String indent) {
        return "ImportNamespaceSpecifier" + formatField(indent, "local", local);
    }
}
