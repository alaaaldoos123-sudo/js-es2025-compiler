package ast.expr;

import ast.ASTNode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ArrayExpression extends ASTNode {

    private final List<ASTNode> elements;

    public ArrayExpression(List<ASTNode> elements) {
        this.elements = Collections.unmodifiableList(new ArrayList<>(elements));
    }

    public List<ASTNode> getElements() {
        return elements;
    }

    @Override
    public String prettyPrint(String indent) {
        return "ArrayExpression" + formatList(indent, "elements", elements);
    }
}
