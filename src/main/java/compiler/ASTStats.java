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
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.io.PrintStream;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ASTStats {

    public record StatsReport(
            int parseTreeRuleNodes,
            int parseTreeTerminalNodes,
            int parseTreeEofNodes,
            int parseTreeMaxDepth,
            int astTotalNodes,
            int astMaxDepth,
            Map<String, Integer> astCategoryCounts
    ) {
        public int parseTreeTotalWithEof() {
            return parseTreeRuleNodes + parseTreeTerminalNodes + parseTreeEofNodes;
        }

        public int parseTreeTotalWithoutEof() {
            return parseTreeRuleNodes + parseTreeTerminalNodes;
        }

        public double reductionPercent() {
            int pt = parseTreeTotalWithEof();
            if (pt == 0) {
                return 0.0;
            }
            return ((pt - astTotalNodes) / (double) pt) * 100.0;
        }

        public void print(PrintStream out) {
            out.println("Tree Comparison & AST Statistics");
            out.println("---");
            out.printf("Parse Tree (Phase 2) [excludes HIDDEN channel]:%n");
            out.printf("  Rule Nodes       : %d%n", parseTreeRuleNodes);
            out.printf("  Terminal Tokens  : %d (excluding EOF)%n", parseTreeTerminalNodes);
            out.printf("  EOF Nodes        : %d%n", parseTreeEofNodes);
            out.printf("  Total Nodes      : %d (%d without EOF)%n",
                    parseTreeTotalWithEof(), parseTreeTotalWithoutEof());
            out.printf("  Max Depth        : %d%n", parseTreeMaxDepth);
            out.println();
            out.printf("Abstract Syntax Tree (Phase 3):%n");
            out.printf("  Total Nodes      : %d%n", astTotalNodes);
            out.printf("  Max Depth        : %d%n", astMaxDepth);
            out.println("  By Category:");
            for (Map.Entry<String, Integer> entry : astCategoryCounts.entrySet()) {
                out.printf("    %-14s : %d%n", entry.getKey(), entry.getValue());
            }
            out.println();
            out.printf(Locale.ROOT, "Reduction (Parse Tree -> AST): %.2f%% (%d -> %d nodes)%n",
                    reductionPercent(), parseTreeTotalWithEof(), astTotalNodes);
            out.printf("Depth Comparison             : Parse Tree = %d vs AST = %d%n",
                    parseTreeMaxDepth, astMaxDepth);
        }
    }

    private int ptRules;
    private int ptTerminals;
    private int ptEof;
    private int ptMaxDepth;

    private int astNodes;
    private int astMaxDepth;
    private Map<String, Integer> categories;

    public StatsReport analyze(ParseTree parseTree, ASTNode astRoot) {
        ptRules = 0;
        ptTerminals = 0;
        ptEof = 0;
        ptMaxDepth = 0;

        astNodes = 0;
        astMaxDepth = 0;
        categories = new LinkedHashMap<>();
        categories.put("Program", 0);
        categories.put("Declaration", 0);
        categories.put("Statement", 0);
        categories.put("Expression", 0);
        categories.put("Pattern", 0);
        categories.put("Module", 0);
        categories.put("Leaf", 0);

        if (parseTree != null) {
            walkParseTree(parseTree, 1);
        }
        if (astRoot != null) {
            walkAst(astRoot, 1);
        }

        return new StatsReport(
                ptRules,
                ptTerminals,
                ptEof,
                ptMaxDepth,
                astNodes,
                astMaxDepth,
                Collections.unmodifiableMap(new LinkedHashMap<>(categories))
        );
    }

    public static String classify(ASTNode node) {
        if (node instanceof Program) {
            return "Program";
        }
        if (node instanceof Identifier
                || node instanceof Literal
                || node instanceof PrivateIdentifier
                || node instanceof TemplateElement
                || node instanceof ThisExpression
                || node instanceof Super
                || node instanceof EmptyStatement
                || node instanceof DebuggerStatement) {
            return "Leaf";
        }
        if (node instanceof VariableDeclaration
                || node instanceof VariableDeclarator
                || node instanceof FunctionDeclaration
                || node instanceof ClassDeclaration
                || node instanceof ClassBody
                || node instanceof MethodDefinition
                || node instanceof PropertyDefinition
                || node instanceof StaticBlock) {
            return "Declaration";
        }
        if (node instanceof BlockStatement
                || node instanceof ExpressionStatement
                || node instanceof IfStatement
                || node instanceof SwitchStatement
                || node instanceof SwitchCase
                || node instanceof ForStatement
                || node instanceof ForInStatement
                || node instanceof ForOfStatement
                || node instanceof WhileStatement
                || node instanceof DoWhileStatement
                || node instanceof WithStatement
                || node instanceof ContinueStatement
                || node instanceof BreakStatement
                || node instanceof ReturnStatement
                || node instanceof ThrowStatement
                || node instanceof TryStatement
                || node instanceof CatchClause
                || node instanceof LabeledStatement) {
            return "Statement";
        }
        if (node instanceof ArrayPattern
                || node instanceof ObjectPattern
                || node instanceof RestElement
                || node instanceof AssignmentPattern) {
            return "Pattern";
        }
        if (node instanceof ImportDeclaration
                || node instanceof ImportSpecifier
                || node instanceof ImportDefaultSpecifier
                || node instanceof ImportNamespaceSpecifier
                || node instanceof ExportNamedDeclaration
                || node instanceof ExportDefaultDeclaration
                || node instanceof ExportAllDeclaration
                || node instanceof ExportSpecifier) {
            return "Module";
        }
        return "Expression";
    }

    private void walkParseTree(ParseTree node, int depth) {
        if (depth > ptMaxDepth) {
            ptMaxDepth = depth;
        }
        if (node instanceof TerminalNode terminal) {
            if (terminal.getSymbol() != null && terminal.getSymbol().getType() == Token.EOF) {
                ptEof++;
            } else {
                ptTerminals++;
            }
            return;
        }
        ptRules++;
        int count = node.getChildCount();
        for (int i = 0; i < count; i++) {
            walkParseTree(node.getChild(i), depth + 1);
        }
    }

    private void walkAst(ASTNode node, int depth) {
        if (node == null) {
            return;
        }
        astNodes++;
        if (depth > astMaxDepth) {
            astMaxDepth = depth;
        }
        String cat = classify(node);
        categories.put(cat, categories.getOrDefault(cat, 0) + 1);

        int next = depth + 1;
        if (node instanceof Program n) {
            walkList(n.getBody(), next);
        } else if (node instanceof VariableDeclaration n) {
            walkList(n.getDeclarations(), next);
        } else if (node instanceof VariableDeclarator n) {
            walkAst(n.getId(), next);
            walkAst(n.getInit(), next);
        } else if (node instanceof FunctionDeclaration n) {
            walkAst(n.getId(), next);
            walkList(n.getParams(), next);
            walkAst(n.getBody(), next);
        } else if (node instanceof ClassDeclaration n) {
            walkAst(n.getId(), next);
            walkAst(n.getSuperClass(), next);
            walkAst(n.getBody(), next);
        } else if (node instanceof ClassBody n) {
            walkList(n.getBody(), next);
        } else if (node instanceof MethodDefinition n) {
            walkAst(n.getKey(), next);
            walkAst(n.getValue(), next);
        } else if (node instanceof PropertyDefinition n) {
            walkAst(n.getKey(), next);
            walkAst(n.getValue(), next);
        } else if (node instanceof StaticBlock n) {
            walkList(n.getBody(), next);
        } else if (node instanceof BlockStatement n) {
            walkList(n.getBody(), next);
        } else if (node instanceof ExpressionStatement n) {
            walkAst(n.getExpression(), next);
        } else if (node instanceof IfStatement n) {
            walkAst(n.getTest(), next);
            walkAst(n.getConsequent(), next);
            walkAst(n.getAlternate(), next);
        } else if (node instanceof SwitchStatement n) {
            walkAst(n.getDiscriminant(), next);
            walkList(n.getCases(), next);
        } else if (node instanceof SwitchCase n) {
            walkAst(n.getTest(), next);
            walkList(n.getConsequent(), next);
        } else if (node instanceof ForStatement n) {
            walkAst(n.getInit(), next);
            walkAst(n.getTest(), next);
            walkAst(n.getUpdate(), next);
            walkAst(n.getBody(), next);
        } else if (node instanceof ForInStatement n) {
            walkAst(n.getLeft(), next);
            walkAst(n.getRight(), next);
            walkAst(n.getBody(), next);
        } else if (node instanceof ForOfStatement n) {
            walkAst(n.getLeft(), next);
            walkAst(n.getRight(), next);
            walkAst(n.getBody(), next);
        } else if (node instanceof WhileStatement n) {
            walkAst(n.getTest(), next);
            walkAst(n.getBody(), next);
        } else if (node instanceof DoWhileStatement n) {
            walkAst(n.getBody(), next);
            walkAst(n.getTest(), next);
        } else if (node instanceof WithStatement n) {
            walkAst(n.getObject(), next);
            walkAst(n.getBody(), next);
        } else if (node instanceof ContinueStatement n) {
            walkAst(n.getLabel(), next);
        } else if (node instanceof BreakStatement n) {
            walkAst(n.getLabel(), next);
        } else if (node instanceof ReturnStatement n) {
            walkAst(n.getArgument(), next);
        } else if (node instanceof ThrowStatement n) {
            walkAst(n.getArgument(), next);
        } else if (node instanceof TryStatement n) {
            walkAst(n.getBlock(), next);
            walkAst(n.getHandler(), next);
            walkAst(n.getFinalizer(), next);
        } else if (node instanceof CatchClause n) {
            walkAst(n.getParam(), next);
            walkAst(n.getBody(), next);
        } else if (node instanceof LabeledStatement n) {
            walkAst(n.getLabel(), next);
            walkAst(n.getBody(), next);
        } else if (node instanceof BinaryExpression n) {
            walkAst(n.getLeft(), next);
            walkAst(n.getRight(), next);
        } else if (node instanceof LogicalExpression n) {
            walkAst(n.getLeft(), next);
            walkAst(n.getRight(), next);
        } else if (node instanceof UnaryExpression n) {
            walkAst(n.getArgument(), next);
        } else if (node instanceof UpdateExpression n) {
            walkAst(n.getArgument(), next);
        } else if (node instanceof AssignmentExpression n) {
            walkAst(n.getLeft(), next);
            walkAst(n.getRight(), next);
        } else if (node instanceof ConditionalExpression n) {
            walkAst(n.getTest(), next);
            walkAst(n.getConsequent(), next);
            walkAst(n.getAlternate(), next);
        } else if (node instanceof SequenceExpression n) {
            walkList(n.getExpressions(), next);
        } else if (node instanceof CallExpression n) {
            walkAst(n.getCallee(), next);
            walkList(n.getArguments(), next);
        } else if (node instanceof NewExpression n) {
            walkAst(n.getCallee(), next);
            walkList(n.getArguments(), next);
        } else if (node instanceof MemberExpression n) {
            walkAst(n.getObject(), next);
            walkAst(n.getProperty(), next);
        } else if (node instanceof ArrayExpression n) {
            walkList(n.getElements(), next);
        } else if (node instanceof ObjectExpression n) {
            walkList(n.getProperties(), next);
        } else if (node instanceof Property n) {
            walkAst(n.getKey(), next);
            walkAst(n.getValue(), next);
        } else if (node instanceof SpreadElement n) {
            walkAst(n.getArgument(), next);
        } else if (node instanceof FunctionExpression n) {
            walkAst(n.getId(), next);
            walkList(n.getParams(), next);
            walkAst(n.getBody(), next);
        } else if (node instanceof ArrowFunctionExpression n) {
            walkList(n.getParams(), next);
            walkAst(n.getBody(), next);
        } else if (node instanceof ClassExpression n) {
            walkAst(n.getId(), next);
            walkAst(n.getSuperClass(), next);
            walkAst(n.getBody(), next);
        } else if (node instanceof AwaitExpression n) {
            walkAst(n.getArgument(), next);
        } else if (node instanceof YieldExpression n) {
            walkAst(n.getArgument(), next);
        } else if (node instanceof TemplateLiteral n) {
            walkList(n.getQuasis(), next);
            walkList(n.getExpressions(), next);
        } else if (node instanceof TaggedTemplateExpression n) {
            walkAst(n.getTag(), next);
            walkAst(n.getQuasi(), next);
        } else if (node instanceof MetaProperty n) {
            walkAst(n.getMeta(), next);
            walkAst(n.getProperty(), next);
        } else if (node instanceof ImportExpression n) {
            walkAst(n.getSource(), next);
            walkAst(n.getOptions(), next);
        } else if (node instanceof ArrayPattern n) {
            walkList(n.getElements(), next);
        } else if (node instanceof ObjectPattern n) {
            walkList(n.getProperties(), next);
        } else if (node instanceof RestElement n) {
            walkAst(n.getArgument(), next);
        } else if (node instanceof AssignmentPattern n) {
            walkAst(n.getLeft(), next);
            walkAst(n.getRight(), next);
        } else if (node instanceof ImportDeclaration n) {
            walkList(n.getSpecifiers(), next);
            walkAst(n.getSource(), next);
        } else if (node instanceof ImportSpecifier n) {
            walkAst(n.getImported(), next);
            walkAst(n.getLocal(), next);
        } else if (node instanceof ImportDefaultSpecifier n) {
            walkAst(n.getLocal(), next);
        } else if (node instanceof ImportNamespaceSpecifier n) {
            walkAst(n.getLocal(), next);
        } else if (node instanceof ExportNamedDeclaration n) {
            walkAst(n.getDeclaration(), next);
            walkList(n.getSpecifiers(), next);
            walkAst(n.getSource(), next);
        } else if (node instanceof ExportDefaultDeclaration n) {
            walkAst(n.getDeclaration(), next);
        } else if (node instanceof ExportAllDeclaration n) {
            walkAst(n.getExported(), next);
            walkAst(n.getSource(), next);
        } else if (node instanceof ExportSpecifier n) {
            walkAst(n.getLocal(), next);
            walkAst(n.getExported(), next);
        }
    }

    private void walkList(List<? extends ASTNode> items, int depth) {
        if (items == null) {
            return;
        }
        for (ASTNode item : items) {
            walkAst(item, depth);
        }
    }
}
