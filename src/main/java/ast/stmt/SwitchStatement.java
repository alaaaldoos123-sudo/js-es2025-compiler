package ast.stmt;

import ast.ASTNode;

import java.util.Collections;
import java.util.List;

public class SwitchStatement extends ASTNode {

    private final ASTNode discriminant;
    private final List<ASTNode> cases;

    public SwitchStatement(ASTNode discriminant, List<ASTNode> cases) {
        this.discriminant = discriminant;
        this.cases = Collections.unmodifiableList(cases);
    }

    public ASTNode getDiscriminant() {
        return discriminant;
    }

    public List<ASTNode> getCases() {
        return cases;
    }

    @Override
    public String prettyPrint(String indent) {
        return "SwitchStatement"
                + formatField(indent, "discriminant", discriminant)
                + formatList(indent, "cases", cases);
    }
}
