package ast.stmt;

import ast.ASTNode;

import java.util.Collections;
import java.util.List;

public class SwitchCase extends ASTNode {

    private final ASTNode test;
    private final List<ASTNode> consequent;

    public SwitchCase(ASTNode test, List<ASTNode> consequent) {
        this.test = test;
        this.consequent = Collections.unmodifiableList(consequent);
    }

    public ASTNode getTest() {
        return test;
    }

    public List<ASTNode> getConsequent() {
        return consequent;
    }

    @Override
    public String prettyPrint(String indent) {
        String header = test == null ? "SwitchCase [default]" : "SwitchCase";
        return header
                + formatField(indent, "test", test)
                + formatList(indent, "consequent", consequent);
    }
}
