package ast.decl;

import ast.ASTNode;

import java.util.Collections;
import java.util.List;

public class VariableDeclaration extends ASTNode {

    private final String kind;
    private final List<ASTNode> declarations;

    public VariableDeclaration(String kind, List<ASTNode> declarations) {
        this.kind = kind;
        this.declarations = Collections.unmodifiableList(declarations);
    }

    public String getKind() {
        return kind;
    }

    public List<ASTNode> getDeclarations() {
        return declarations;
    }

    @Override
    public String prettyPrint(String indent) {
        return "VariableDeclaration [" + kind + "]" + formatList(indent, "declarations", declarations);
    }
}
