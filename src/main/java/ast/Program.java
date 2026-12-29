package ast;

import java.util.Collections;
import java.util.List;

public class Program extends ASTNode {

    private final List<ASTNode> body;

    public Program(List<ASTNode> body) {
        this.body = Collections.unmodifiableList(body);
    }

    public List<ASTNode> getBody() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return "Program" + formatList(indent, "body", body);
    }
}
