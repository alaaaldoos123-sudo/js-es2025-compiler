package ast.decl;

import ast.ASTNode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FunctionDeclaration extends ASTNode {

    private final ASTNode id;
    private final List<ASTNode> params;
    private final ASTNode body;
    private final boolean async;
    private final boolean generator;

    public FunctionDeclaration(ASTNode id, List<ASTNode> params, ASTNode body, boolean async, boolean generator) {
        this.id = id;
        this.params = Collections.unmodifiableList(params);
        this.body = body;
        this.async = async;
        this.generator = generator;
    }

    public ASTNode getId() {
        return id;
    }

    public List<ASTNode> getParams() {
        return params;
    }

    public ASTNode getBody() {
        return body;
    }

    public boolean isAsync() {
        return async;
    }

    public boolean isGenerator() {
        return generator;
    }

    @Override
    public String prettyPrint(String indent) {
        StringBuilder header = new StringBuilder("FunctionDeclaration");
        List<String> flags = new ArrayList<>();
        if (async) {
            flags.add("async");
        }
        if (generator) {
            flags.add("generator");
        }
        if (!flags.isEmpty()) {
            header.append(" [").append(String.join(", ", flags)).append("]");
        }
        return header
                + formatField(indent, "id", id)
                + formatList(indent, "params", params)
                + formatField(indent, "body", body);
    }
}
