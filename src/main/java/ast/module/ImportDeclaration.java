package ast.module;

import ast.ASTNode;

import java.util.Collections;
import java.util.List;

public class ImportDeclaration extends ASTNode {

    private final List<ASTNode> specifiers;
    private final ASTNode source;

    public ImportDeclaration(List<ASTNode> specifiers, ASTNode source) {
        this.specifiers = Collections.unmodifiableList(specifiers);
        this.source = source;
    }

    public List<ASTNode> getSpecifiers() {
        return specifiers;
    }

    public ASTNode getSource() {
        return source;
    }

    @Override
    public String prettyPrint(String indent) {
        return "ImportDeclaration"
                + formatList(indent, "specifiers", specifiers)
                + formatField(indent, "source", source);
    }
}
