package ast.expr;

import ast.ASTNode;

public class TaggedTemplateExpression extends ASTNode {

    private final ASTNode tag;
    private final ASTNode quasi;

    public TaggedTemplateExpression(ASTNode tag, ASTNode quasi) {
        this.tag = tag;
        this.quasi = quasi;
    }

    public ASTNode getTag() {
        return tag;
    }

    public ASTNode getQuasi() {
        return quasi;
    }

    @Override
    public String prettyPrint(String indent) {
        return "TaggedTemplateExpression"
                + formatField(indent, "tag", tag)
                + formatField(indent, "quasi", quasi);
    }
}
