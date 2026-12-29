package ast.stmt;

import ast.ASTNode;

import java.util.Collections;
import java.util.List;

public class BlockStatement extends ASTNode {

    private final List<ASTNode> body;

    public BlockStatement(List<ASTNode> body) {
        this.body = Collections.unmodifiableList(body);
    }

    public List<ASTNode> getBody() {
        return body;
    }

    @Override
    public String prettyPrint(String indent) {
        return "BlockStatement" + formatList(indent, "body", body);
    }
}
