package ast.module;

import ast.ASTNode;

import java.util.Collections;
import java.util.List;

public class ExportNamedDeclaration extends ASTNode {

    private final ASTNode declaration;
    private final List<ASTNode> specifiers;
    private final ASTNode source;

    public ExportNamedDeclaration(ASTNode declaration, List<ASTNode> specifiers, ASTNode source) {
        this.declaration = declaration;
        this.specifiers = Collections.unmodifiableList(specifiers);
        this.source = source;
    }

    public ASTNode getDeclaration() {
        return declaration;
    }

    public List<ASTNode> getSpecifiers() {
        return specifiers;
    }

    public ASTNode getSource() {
        return source;
    }

    @Override
    public String prettyPrint(String indent) {
        return "ExportNamedDeclaration"
                + formatField(indent, "declaration", declaration)
                + formatList(indent, "specifiers", specifiers)
                + formatField(indent, "source", source);
    }
}
