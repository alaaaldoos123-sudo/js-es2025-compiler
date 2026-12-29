package ast.pattern;

import ast.ASTNode;

import java.util.Collections;
import java.util.List;

public class ArrayPattern extends ASTNode {

    private final List<ASTNode> elements;

    public ArrayPattern(List<ASTNode> elements) {
        this.elements = Collections.unmodifiableList(elements);
    }

    public List<ASTNode> getElements() {
        return elements;
    }

    @Override
    public String prettyPrint(String indent) {
        return "ArrayPattern" + formatList(indent, "elements", elements);
    }
}
