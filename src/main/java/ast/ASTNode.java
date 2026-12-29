package ast;

import java.util.List;

public abstract class ASTNode {

    private int line;
    private int column;

    protected ASTNode() {
    }

    protected ASTNode(int line, int column) {
        this.line = line;
        this.column = column;
    }

    public int getLine() {
        return line;
    }

    public int getColumn() {
        return column;
    }

    public ASTNode withLocation(int line, int column) {
        this.line = line;
        this.column = column;
        return this;
    }

    public abstract String prettyPrint(String indent);

    protected static String formatField(String indent, String fieldName, ASTNode child) {
        String childIndent = indent + "  ";
        if (child == null) {
            return "\n" + childIndent + fieldName + ": null";
        }
        return "\n" + childIndent + fieldName + ": " + child.prettyPrint(childIndent);
    }

    protected static String formatProperty(String indent, String fieldName, String value) {
        return "\n" + indent + "  " + fieldName + ": " + value;
    }

    protected static String formatList(String indent, String fieldName, List<? extends ASTNode> items) {
        String fieldIndent = indent + "  ";
        if (items == null || items.isEmpty()) {
            return "\n" + fieldIndent + fieldName + ": []";
        }
        String itemIndent = fieldIndent + "  ";
        StringBuilder sb = new StringBuilder();
        sb.append("\n").append(fieldIndent).append(fieldName).append(":");
        for (ASTNode item : items) {
            sb.append("\n").append(itemIndent);
            if (item == null) {
                sb.append("null");
            } else {
                sb.append(item.prettyPrint(itemIndent));
            }
        }
        return sb.toString();
    }
}
