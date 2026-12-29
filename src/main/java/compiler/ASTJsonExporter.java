package compiler;

import ast.ASTNode;
import ast.Program;
import ast.decl.ClassBody;
import ast.decl.ClassDeclaration;
import ast.decl.FunctionDeclaration;
import ast.decl.MethodDefinition;
import ast.decl.PropertyDefinition;
import ast.decl.StaticBlock;
import ast.decl.VariableDeclaration;
import ast.decl.VariableDeclarator;
import ast.expr.ArrayExpression;
import ast.expr.ArrowFunctionExpression;
import ast.expr.AssignmentExpression;
import ast.expr.AwaitExpression;
import ast.expr.BinaryExpression;
import ast.expr.CallExpression;
import ast.expr.ClassExpression;
import ast.expr.ConditionalExpression;
import ast.expr.FunctionExpression;
import ast.expr.Identifier;
import ast.expr.ImportExpression;
import ast.expr.Literal;
import ast.expr.LogicalExpression;
import ast.expr.MemberExpression;
import ast.expr.MetaProperty;
import ast.expr.NewExpression;
import ast.expr.ObjectExpression;
import ast.expr.PrivateIdentifier;
import ast.expr.Property;
import ast.expr.SequenceExpression;
import ast.expr.SpreadElement;
import ast.expr.Super;
import ast.expr.TaggedTemplateExpression;
import ast.expr.TemplateElement;
import ast.expr.TemplateLiteral;
import ast.expr.ThisExpression;
import ast.expr.UnaryExpression;
import ast.expr.UpdateExpression;
import ast.expr.YieldExpression;
import ast.module.ExportAllDeclaration;
import ast.module.ExportDefaultDeclaration;
import ast.module.ExportNamedDeclaration;
import ast.module.ExportSpecifier;
import ast.module.ImportDeclaration;
import ast.module.ImportDefaultSpecifier;
import ast.module.ImportNamespaceSpecifier;
import ast.module.ImportSpecifier;
import ast.pattern.ArrayPattern;
import ast.pattern.AssignmentPattern;
import ast.pattern.ObjectPattern;
import ast.pattern.RestElement;
import ast.stmt.BlockStatement;
import ast.stmt.BreakStatement;
import ast.stmt.CatchClause;
import ast.stmt.ContinueStatement;
import ast.stmt.DebuggerStatement;
import ast.stmt.DoWhileStatement;
import ast.stmt.EmptyStatement;
import ast.stmt.ExpressionStatement;
import ast.stmt.ForInStatement;
import ast.stmt.ForOfStatement;
import ast.stmt.ForStatement;
import ast.stmt.IfStatement;
import ast.stmt.LabeledStatement;
import ast.stmt.ReturnStatement;
import ast.stmt.SwitchCase;
import ast.stmt.SwitchStatement;
import ast.stmt.ThrowStatement;
import ast.stmt.TryStatement;
import ast.stmt.WhileStatement;
import ast.stmt.WithStatement;

import java.math.BigInteger;
import java.util.List;

public class ASTJsonExporter {

    private final boolean includeMetadata;

    public ASTJsonExporter() {
        this(false);
    }

    public ASTJsonExporter(boolean includeMetadata) {
        this.includeMetadata = includeMetadata;
    }

    public String export(ASTNode root) {
        StringBuilder sb = new StringBuilder();
        writeNode(root, 0, sb);
        return sb.toString();
    }

    private void writeNode(ASTNode node, int depth, StringBuilder sb) {
        if (node == null) {
            sb.append("null");
            return;
        }

        ObjectWriter w = new ObjectWriter(sb, depth);
        w.open();
        w.stringField("type", node.getClass().getSimpleName());

        if (includeMetadata) {
            w.stringField("category", ASTStats.classify(node));
            w.rawField("loc", "{\"line\": " + node.getLine() + ", \"column\": " + node.getColumn() + "}");
        }

        if (node instanceof Program n) {
            w.listField("body", n.getBody());
        } else if (node instanceof VariableDeclaration n) {
            w.listField("declarations", n.getDeclarations());
            w.stringField("kind", n.getKind());
        } else if (node instanceof VariableDeclarator n) {
            w.nodeField("id", n.getId());
            w.nodeField("init", n.getInit());
        } else if (node instanceof FunctionDeclaration n) {
            w.nodeField("id", n.getId());
            w.listField("params", n.getParams());
            w.nodeField("body", n.getBody());
            w.boolField("async", n.isAsync());
            w.boolField("generator", n.isGenerator());
        } else if (node instanceof ClassDeclaration n) {
            w.nodeField("id", n.getId());
            w.nodeField("superClass", n.getSuperClass());
            w.nodeField("body", n.getBody());
        } else if (node instanceof ClassBody n) {
            w.listField("body", n.getBody());
        } else if (node instanceof MethodDefinition n) {
            w.nodeField("key", n.getKey());
            w.nodeField("value", n.getValue());
            w.stringField("kind", n.getKind());
            w.boolField("computed", n.isComputed());
            w.boolField("static", n.isStatic());
        } else if (node instanceof PropertyDefinition n) {
            w.nodeField("key", n.getKey());
            w.nodeField("value", n.getValue());
            w.boolField("computed", n.isComputed());
            w.boolField("static", n.isStatic());
        } else if (node instanceof StaticBlock n) {
            w.listField("body", n.getBody());
        } else if (node instanceof BlockStatement n) {
            w.listField("body", n.getBody());
        } else if (node instanceof EmptyStatement) {
            // type only
        } else if (node instanceof ExpressionStatement n) {
            w.nodeField("expression", n.getExpression());
        } else if (node instanceof IfStatement n) {
            w.nodeField("test", n.getTest());
            w.nodeField("consequent", n.getConsequent());
            w.nodeField("alternate", n.getAlternate());
        } else if (node instanceof SwitchStatement n) {
            w.nodeField("discriminant", n.getDiscriminant());
            w.listField("cases", n.getCases());
        } else if (node instanceof SwitchCase n) {
            w.nodeField("test", n.getTest());
            w.listField("consequent", n.getConsequent());
        } else if (node instanceof ForStatement n) {
            w.nodeField("init", n.getInit());
            w.nodeField("test", n.getTest());
            w.nodeField("update", n.getUpdate());
            w.nodeField("body", n.getBody());
        } else if (node instanceof ForInStatement n) {
            w.nodeField("left", n.getLeft());
            w.nodeField("right", n.getRight());
            w.nodeField("body", n.getBody());
        } else if (node instanceof ForOfStatement n) {
            w.nodeField("left", n.getLeft());
            w.nodeField("right", n.getRight());
            w.nodeField("body", n.getBody());
            w.boolField("await", n.isAwait());
        } else if (node instanceof WhileStatement n) {
            w.nodeField("test", n.getTest());
            w.nodeField("body", n.getBody());
        } else if (node instanceof DoWhileStatement n) {
            w.nodeField("body", n.getBody());
            w.nodeField("test", n.getTest());
        } else if (node instanceof WithStatement n) {
            w.nodeField("object", n.getObject());
            w.nodeField("body", n.getBody());
        } else if (node instanceof ContinueStatement n) {
            w.nodeField("label", n.getLabel());
        } else if (node instanceof BreakStatement n) {
            w.nodeField("label", n.getLabel());
        } else if (node instanceof ReturnStatement n) {
            w.nodeField("argument", n.getArgument());
        } else if (node instanceof ThrowStatement n) {
            w.nodeField("argument", n.getArgument());
        } else if (node instanceof TryStatement n) {
            w.nodeField("block", n.getBlock());
            w.nodeField("handler", n.getHandler());
            w.nodeField("finalizer", n.getFinalizer());
        } else if (node instanceof CatchClause n) {
            w.nodeField("param", n.getParam());
            w.nodeField("body", n.getBody());
        } else if (node instanceof DebuggerStatement) {
            // type only
        } else if (node instanceof LabeledStatement n) {
            w.nodeField("label", n.getLabel());
            w.nodeField("body", n.getBody());
        } else if (node instanceof Identifier n) {
            w.stringField("name", n.getName());
        } else if (node instanceof Literal n) {
            writeLiteralFields(w, n);
        } else if (node instanceof PrivateIdentifier n) {
            w.stringField("name", n.getName());
        } else if (node instanceof ThisExpression) {
            // type only
        } else if (node instanceof Super) {
            // type only
        } else if (node instanceof TemplateElement n) {
            String valueObj = "{\"raw\": " + quote(n.getRaw()) + ", \"cooked\": " + quote(n.getCooked()) + "}";
            w.rawField("value", valueObj);
            w.boolField("tail", n.isTail());
        } else if (node instanceof BinaryExpression n) {
            w.stringField("operator", n.getOperator());
            w.nodeField("left", n.getLeft());
            w.nodeField("right", n.getRight());
        } else if (node instanceof LogicalExpression n) {
            w.stringField("operator", n.getOperator());
            w.nodeField("left", n.getLeft());
            w.nodeField("right", n.getRight());
        } else if (node instanceof UnaryExpression n) {
            w.stringField("operator", n.getOperator());
            w.boolField("prefix", n.isPrefix());
            w.nodeField("argument", n.getArgument());
        } else if (node instanceof UpdateExpression n) {
            w.stringField("operator", n.getOperator());
            w.nodeField("argument", n.getArgument());
            w.boolField("prefix", n.isPrefix());
        } else if (node instanceof AssignmentExpression n) {
            w.stringField("operator", n.getOperator());
            w.nodeField("left", n.getLeft());
            w.nodeField("right", n.getRight());
        } else if (node instanceof ConditionalExpression n) {
            w.nodeField("test", n.getTest());
            w.nodeField("consequent", n.getConsequent());
            w.nodeField("alternate", n.getAlternate());
        } else if (node instanceof SequenceExpression n) {
            w.listField("expressions", n.getExpressions());
        } else if (node instanceof CallExpression n) {
            w.nodeField("callee", n.getCallee());
            w.listField("arguments", n.getArguments());
            w.boolField("optional", n.isOptional());
        } else if (node instanceof NewExpression n) {
            w.nodeField("callee", n.getCallee());
            w.listField("arguments", n.getArguments());
        } else if (node instanceof MemberExpression n) {
            w.nodeField("object", n.getObject());
            w.nodeField("property", n.getProperty());
            w.boolField("computed", n.isComputed());
            w.boolField("optional", n.isOptional());
        } else if (node instanceof ArrayExpression n) {
            w.listField("elements", n.getElements());
        } else if (node instanceof ObjectExpression n) {
            w.listField("properties", n.getProperties());
        } else if (node instanceof Property n) {
            w.nodeField("key", n.getKey());
            w.nodeField("value", n.getValue());
            w.stringField("kind", n.getKind());
            w.boolField("method", n.isMethod());
            w.boolField("shorthand", n.isShorthand());
            w.boolField("computed", n.isComputed());
        } else if (node instanceof SpreadElement n) {
            w.nodeField("argument", n.getArgument());
        } else if (node instanceof FunctionExpression n) {
            w.nodeField("id", n.getId());
            w.listField("params", n.getParams());
            w.nodeField("body", n.getBody());
            w.boolField("async", n.isAsync());
            w.boolField("generator", n.isGenerator());
        } else if (node instanceof ArrowFunctionExpression n) {
            w.listField("params", n.getParams());
            w.nodeField("body", n.getBody());
            w.boolField("async", n.isAsync());
            w.boolField("expression", n.isExpression());
        } else if (node instanceof ClassExpression n) {
            w.nodeField("id", n.getId());
            w.nodeField("superClass", n.getSuperClass());
            w.nodeField("body", n.getBody());
        } else if (node instanceof AwaitExpression n) {
            w.nodeField("argument", n.getArgument());
        } else if (node instanceof YieldExpression n) {
            w.nodeField("argument", n.getArgument());
            w.boolField("delegate", n.isDelegate());
        } else if (node instanceof TemplateLiteral n) {
            w.listField("quasis", n.getQuasis());
            w.listField("expressions", n.getExpressions());
        } else if (node instanceof TaggedTemplateExpression n) {
            w.nodeField("tag", n.getTag());
            w.nodeField("quasi", n.getQuasi());
        } else if (node instanceof MetaProperty n) {
            w.nodeField("meta", n.getMeta());
            w.nodeField("property", n.getProperty());
        } else if (node instanceof ImportExpression n) {
            w.nodeField("source", n.getSource());
            if (n.getOptions() != null) {
                w.nodeField("options", n.getOptions());
            }
        } else if (node instanceof ArrayPattern n) {
            w.listField("elements", n.getElements());
        } else if (node instanceof ObjectPattern n) {
            w.listField("properties", n.getProperties());
        } else if (node instanceof RestElement n) {
            w.nodeField("argument", n.getArgument());
        } else if (node instanceof AssignmentPattern n) {
            w.nodeField("left", n.getLeft());
            w.nodeField("right", n.getRight());
        } else if (node instanceof ImportDeclaration n) {
            w.listField("specifiers", n.getSpecifiers());
            w.nodeField("source", n.getSource());
        } else if (node instanceof ImportSpecifier n) {
            w.nodeField("imported", n.getImported());
            w.nodeField("local", n.getLocal());
        } else if (node instanceof ImportDefaultSpecifier n) {
            w.nodeField("local", n.getLocal());
        } else if (node instanceof ImportNamespaceSpecifier n) {
            w.nodeField("local", n.getLocal());
        } else if (node instanceof ExportNamedDeclaration n) {
            w.nodeField("declaration", n.getDeclaration());
            w.listField("specifiers", n.getSpecifiers());
            w.nodeField("source", n.getSource());
        } else if (node instanceof ExportDefaultDeclaration n) {
            w.nodeField("declaration", n.getDeclaration());
        } else if (node instanceof ExportAllDeclaration n) {
            w.nodeField("exported", n.getExported());
            w.nodeField("source", n.getSource());
        } else if (node instanceof ExportSpecifier n) {
            w.nodeField("local", n.getLocal());
            w.nodeField("exported", n.getExported());
        }

        w.close();
    }

    private void writeLiteralFields(ObjectWriter w, Literal lit) {
        Object val = lit.getValue();
        String raw = lit.getRaw();

        if (val == null) {
            w.rawField("value", "null");
        } else if ("undefined".equals(raw) && "undefined".equals(val)) {
            w.rawField("value", "null");
        } else if (val instanceof Boolean b) {
            w.boolField("value", b);
        } else if (val instanceof Long l) {
            w.rawField("value", Long.toString(l));
        } else if (val instanceof Double d) {
            if (Double.isFinite(d)) {
                w.rawField("value", Double.toString(d));
            } else {
                w.rawField("value", "null");
            }
        } else if (val instanceof BigInteger bi) {
            w.rawField("value", "null");
            w.stringField("bigint", bi.toString());
        } else {
            w.stringField("value", val.toString());
        }
        w.stringField("raw", raw);
    }

    private void writeList(List<? extends ASTNode> items, int depth, StringBuilder sb) {
        if (items == null || items.isEmpty()) {
            sb.append("[]");
            return;
        }
        sb.append("[\n");
        for (int i = 0; i < items.size(); i++) {
            appendIndent(sb, depth + 1);
            writeNode(items.get(i), depth + 1, sb);
            if (i + 1 < items.size()) {
                sb.append(',');
            }
            sb.append('\n');
        }
        appendIndent(sb, depth);
        sb.append(']');
    }

    private final class ObjectWriter {
        private final StringBuilder sb;
        private final int depth;
        private boolean first = true;

        ObjectWriter(StringBuilder sb, int depth) {
            this.sb = sb;
            this.depth = depth;
        }

        void open() {
            sb.append('{');
        }

        void close() {
            if (!first) {
                sb.append('\n');
                appendIndent(sb, depth);
            }
            sb.append('}');
        }

        private void startField(String name) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            sb.append('\n');
            appendIndent(sb, depth + 1);
            sb.append(quote(name)).append(": ");
        }

        void stringField(String name, String value) {
            startField(name);
            sb.append(value == null ? "null" : quote(value));
        }

        void boolField(String name, boolean value) {
            startField(name);
            sb.append(value);
        }

        void rawField(String name, String rawJson) {
            startField(name);
            sb.append(rawJson);
        }

        void nodeField(String name, ASTNode child) {
            startField(name);
            writeNode(child, depth + 1, sb);
        }

        void listField(String name, List<? extends ASTNode> items) {
            startField(name);
            writeList(items, depth + 1, sb);
        }
    }

    private static void appendIndent(StringBuilder sb, int depth) {
        for (int i = 0; i < depth; i++) {
            sb.append("  ");
        }
    }

    public static String quote(String s) {
        if (s == null) {
            return "null";
        }
        StringBuilder out = new StringBuilder(s.length() + 2);
        out.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\b' -> out.append("\\b");
                case '\f' -> out.append("\\f");
                case '\n' -> out.append("\\n");
                case '\r' -> out.append("\\r");
                case '\t' -> out.append("\\t");
                default -> {
                    if (c < 0x20) {
                        out.append(String.format("\\u%04x", (int) c));
                    } else {
                        out.append(c);
                    }
                }
            }
        }
        out.append('"');
        return out.toString();
    }
}
