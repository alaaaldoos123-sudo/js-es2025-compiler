package ast.expr;

import ast.ASTNode;

public class ImportExpression extends ASTNode {

    private final ASTNode source;
    private final ASTNode options;

    public ImportExpression(ASTNode source, ASTNode options) {
        this.source = source;
        this.options = options;
    }

    public ASTNode getSource() {
        return source;
    }

    public ASTNode getOptions() {
        return options;
    }

    @Override
    public String prettyPrint(String indent) {
        if (options == null) {
            return "ImportExpression" + formatField(indent, "source", source);
        }
        return "ImportExpression"
                + formatField(indent, "source", source)
                + formatField(indent, "options", options);
    }
}
