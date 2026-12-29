package ast.decl;

import ast.ASTNode;

import java.util.Collections;
import java.util.List;

public class ClassBody extends ASTNode {

    private final List<ASTNode> body;

    public ClassBody(List<ASTNode> body) {
        this.body = Collections.unmodifiableList(body);
    }

    public List<ASTNode> getBody() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return "ClassBody" + formatList(indent, "body", body);
    }
}
