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

import java.io.PrintStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

public class ScopeChecker {

    private static final Set<String> STANDARD_GLOBALS = Set.of(
            "console", "Math", "Object", "Array", "String", "Number", "Boolean",
            "JSON", "Promise", "Symbol", "BigInt", "Date", "RegExp", "Error",
            "TypeError", "RangeError", "SyntaxError", "ReferenceError",
            "Map", "Set", "WeakMap", "WeakSet", "Proxy", "Reflect",
            "parseInt", "parseFloat", "isNaN", "isFinite", "NaN", "Infinity",
            "undefined", "globalThis", "window", "document", "process",
            "setTimeout", "setInterval", "clearTimeout", "clearInterval",
            "fetch", "URL", "Intl", "queueMicrotask", "structuredClone",
            "encodeURI", "decodeURI", "encodeURIComponent", "decodeURIComponent"
    );

    public record SemanticError(int line, int column, String message) {
        public String format() {
            return String.format("Semantic error at line %d, col %d: %s", line, column, message);
        }
    }

    private final boolean strictMode;
    private final Deque<Set<String>> scopes = new ArrayDeque<>();
    private final Deque<Set<String>> functionScopes = new ArrayDeque<>();
    private final Set<FunctionDeclaration> hoistedFunctions =
            Collections.newSetFromMap(new IdentityHashMap<>());
    private final List<SemanticError> errors = new ArrayList<>();

    public ScopeChecker(boolean strictMode) {
        this.strictMode = strictMode;
    }

    public List<SemanticError> check(ASTNode root) {
        scopes.clear();
        functionScopes.clear();
        hoistedFunctions.clear();
        errors.clear();
        if (root != null) {
            visitNode(root);
        }
        return Collections.unmodifiableList(errors);
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    public int getErrorCount() {
        return errors.size();
    }

    public List<SemanticError> getErrors() {
        return Collections.unmodifiableList(errors);
    }

    public void printErrors(PrintStream out) {
        out.printf("Semantic Errors: %d%n", errors.size());
        for (SemanticError err : errors) {
            out.println(err.format());
        }
    }

    private void pushFunctionScope() {
        Set<String> scope = new HashSet<>();
        scopes.push(scope);
        functionScopes.push(scope);
    }

    private void popFunctionScope() {
        scopes.pop();
        functionScopes.pop();
    }

    private void pushBlockScope() {
        scopes.push(new HashSet<>());
    }

    private void popBlockScope() {
        scopes.pop();
    }

    private void declare(Identifier id, boolean functionScoped) {
        if (id == null) {
            return;
        }
        Set<String> targetScope = functionScoped ? functionScopes.peek() : scopes.peek();
        if (targetScope == null) {
            return;
        }
        String name = id.getName();
        if (!targetScope.add(name)) {
            errors.add(new SemanticError(
                    id.getLine(),
                    id.getColumn(),
                    "'" + name + "' already declared in this scope."
            ));
        }
    }

    private void declarePattern(ASTNode pattern, boolean functionScoped) {
        if (pattern == null) {
            return;
        }
        if (pattern instanceof Identifier id) {
            declare(id, functionScoped);
        } else if (pattern instanceof AssignmentPattern assignPat) {
            visitNode(assignPat.getRight());
            declarePattern(assignPat.getLeft(), functionScoped);
        } else if (pattern instanceof RestElement rest) {
            declarePattern(rest.getArgument(), functionScoped);
        } else if (pattern instanceof ArrayPattern arrPat) {
            for (ASTNode elem : arrPat.getElements()) {
                declarePattern(elem, functionScoped);
            }
        } else if (pattern instanceof ObjectPattern objPat) {
            for (ASTNode prop : objPat.getProperties()) {
                if (prop instanceof Property p) {
                    if (p.isComputed()) {
                        visitNode(p.getKey());
                    }
                    declarePattern(p.getValue(), functionScoped);
                } else {
                    declarePattern(prop, functionScoped);
                }
            }
        }
    }

    private void checkLookup(Identifier id) {
        if (id == null) {
            return;
        }
        String name = id.getName();
        for (Set<String> scope : scopes) {
            if (scope.contains(name)) {
                return;
            }
        }
        if (!strictMode && STANDARD_GLOBALS.contains(name)) {
            return;
        }
        errors.add(new SemanticError(
                id.getLine(),
                id.getColumn(),
                "'" + name + "' not declared."
        ));
    }

    private void checkStatementList(List<ASTNode> statements) {
        // Pre-declare hoisted function declarations and top-level imports in current scope
        for (ASTNode stmt : statements) {
            if (stmt instanceof FunctionDeclaration fn && fn.getId() instanceof Identifier id) {
                declare(id, false);
                hoistedFunctions.add(fn);
            } else if (stmt instanceof ExportNamedDeclaration exp
                    && exp.getDeclaration() instanceof FunctionDeclaration fn
                    && fn.getId() instanceof Identifier id) {
                declare(id, false);
                hoistedFunctions.add(fn);
            } else if (stmt instanceof ExportDefaultDeclaration expDef
                    && expDef.getDeclaration() instanceof FunctionDeclaration fn
                    && fn.getId() instanceof Identifier id) {
                declare(id, false);
                hoistedFunctions.add(fn);
            } else if (stmt instanceof ImportDeclaration imp) {
                declareImportSpecifiers(imp);
            }
        }
        for (ASTNode stmt : statements) {
            visitNode(stmt);
        }
    }

    private void declareImportSpecifiers(ImportDeclaration imp) {
        for (ASTNode spec : imp.getSpecifiers()) {
            if (spec instanceof ImportSpecifier is && is.getLocal() instanceof Identifier id) {
                declare(id, false);
            } else if (spec instanceof ImportDefaultSpecifier ids && ids.getLocal() instanceof Identifier id) {
                declare(id, false);
            } else if (spec instanceof ImportNamespaceSpecifier ins && ins.getLocal() instanceof Identifier id) {
                declare(id, false);
            }
        }
    }

    private void visitFunctionBodyStatements(ASTNode body) {
        if (body instanceof BlockStatement block) {
            checkStatementList(block.getBody());
        } else {
            visitNode(body);
        }
    }

    private void visitNode(ASTNode node) {
        if (node == null) {
            return;
        }

        if (node instanceof Program prog) {
            pushFunctionScope();
            checkStatementList(prog.getBody());
            popFunctionScope();
        } else if (node instanceof BlockStatement block) {
            pushBlockScope();
            checkStatementList(block.getBody());
            popBlockScope();
        } else if (node instanceof VariableDeclaration varDecl) {
            boolean isVar = "var".equals(varDecl.getKind());
            for (ASTNode d : varDecl.getDeclarations()) {
                if (d instanceof VariableDeclarator decl) {
                    ASTNode init = decl.getInit();
                    boolean recursiveInit = init instanceof FunctionExpression
                            || init instanceof ArrowFunctionExpression
                            || init instanceof ClassExpression;
                    if (recursiveInit) {
                        declarePattern(decl.getId(), isVar);
                        visitNode(init);
                    } else {
                        visitNode(init);
                        declarePattern(decl.getId(), isVar);
                    }
                }
            }
        } else if (node instanceof FunctionDeclaration fn) {
            if (!hoistedFunctions.contains(fn) && fn.getId() instanceof Identifier id) {
                declare(id, false);
            }
            pushFunctionScope();
            scopes.peek().add("arguments");
            for (ASTNode param : fn.getParams()) {
                declarePattern(param, false);
            }
            visitFunctionBodyStatements(fn.getBody());
            popFunctionScope();
        } else if (node instanceof FunctionExpression fn) {
            pushFunctionScope();
            scopes.peek().add("arguments");
            if (fn.getId() instanceof Identifier id) {
                declare(id, false);
            }
            for (ASTNode param : fn.getParams()) {
                declarePattern(param, false);
            }
            visitFunctionBodyStatements(fn.getBody());
            popFunctionScope();
        } else if (node instanceof ArrowFunctionExpression arrow) {
            pushFunctionScope();
            for (ASTNode param : arrow.getParams()) {
                declarePattern(param, false);
            }
            visitFunctionBodyStatements(arrow.getBody());
            popFunctionScope();
        } else if (node instanceof ClassDeclaration cls) {
            if (cls.getId() instanceof Identifier id) {
                declare(id, false);
            }
            visitNode(cls.getSuperClass());
            visitNode(cls.getBody());
        } else if (node instanceof ClassExpression cls) {
            visitNode(cls.getSuperClass());
            if (cls.getId() instanceof Identifier id) {
                pushBlockScope();
                declare(id, false);
                visitNode(cls.getBody());
                popBlockScope();
            } else {
                visitNode(cls.getBody());
            }
        } else if (node instanceof ClassBody body) {
            for (ASTNode member : body.getBody()) {
                visitNode(member);
            }
        } else if (node instanceof MethodDefinition method) {
            if (method.isComputed()) {
                visitNode(method.getKey());
            }
            visitNode(method.getValue());
        } else if (node instanceof PropertyDefinition field) {
            if (field.isComputed()) {
                visitNode(field.getKey());
            }
            visitNode(field.getValue());
        } else if (node instanceof StaticBlock staticBlock) {
            pushBlockScope();
            checkStatementList(staticBlock.getBody());
            popBlockScope();
        } else if (node instanceof ExpressionStatement exprStmt) {
            visitNode(exprStmt.getExpression());
        } else if (node instanceof ReturnStatement ret) {
            visitNode(ret.getArgument());
        } else if (node instanceof ThrowStatement thr) {
            visitNode(thr.getArgument());
        } else if (node instanceof IfStatement ifStmt) {
            visitNode(ifStmt.getTest());
            visitNode(ifStmt.getConsequent());
            visitNode(ifStmt.getAlternate());
        } else if (node instanceof WhileStatement whileStmt) {
            visitNode(whileStmt.getTest());
            visitNode(whileStmt.getBody());
        } else if (node instanceof DoWhileStatement doStmt) {
            visitNode(doStmt.getBody());
            visitNode(doStmt.getTest());
        } else if (node instanceof ForStatement forStmt) {
            pushBlockScope();
            visitNode(forStmt.getInit());
            visitNode(forStmt.getTest());
            visitNode(forStmt.getUpdate());
            visitNode(forStmt.getBody());
            popBlockScope();
        } else if (node instanceof ForInStatement forIn) {
            pushBlockScope();
            visitNode(forIn.getRight());
            visitNode(forIn.getLeft());
            visitNode(forIn.getBody());
            popBlockScope();
        } else if (node instanceof ForOfStatement forOf) {
            pushBlockScope();
            visitNode(forOf.getRight());
            visitNode(forOf.getLeft());
            visitNode(forOf.getBody());
            popBlockScope();
        } else if (node instanceof SwitchStatement sw) {
            visitNode(sw.getDiscriminant());
            pushBlockScope();
            for (ASTNode c : sw.getCases()) {
                visitNode(c);
            }
            popBlockScope();
        } else if (node instanceof SwitchCase sc) {
            visitNode(sc.getTest());
            for (ASTNode stmt : sc.getConsequent()) {
                visitNode(stmt);
            }
        } else if (node instanceof TryStatement ts) {
            visitNode(ts.getBlock());
            visitNode(ts.getHandler());
            visitNode(ts.getFinalizer());
        } else if (node instanceof CatchClause cc) {
            pushBlockScope();
            declarePattern(cc.getParam(), false);
            visitFunctionBodyStatements(cc.getBody());
            popBlockScope();
        } else if (node instanceof WithStatement ws) {
            visitNode(ws.getObject());
            visitNode(ws.getBody());
        } else if (node instanceof LabeledStatement ls) {
            visitNode(ls.getBody());
        } else if (node instanceof BinaryExpression bin) {
            visitNode(bin.getLeft());
            visitNode(bin.getRight());
        } else if (node instanceof LogicalExpression log) {
            visitNode(log.getLeft());
            visitNode(log.getRight());
        } else if (node instanceof UnaryExpression un) {
            visitNode(un.getArgument());
        } else if (node instanceof UpdateExpression upd) {
            visitNode(upd.getArgument());
        } else if (node instanceof AssignmentExpression assign) {
            visitNode(assign.getLeft());
            visitNode(assign.getRight());
        } else if (node instanceof ConditionalExpression cond) {
            visitNode(cond.getTest());
            visitNode(cond.getConsequent());
            visitNode(cond.getAlternate());
        } else if (node instanceof SequenceExpression seq) {
            for (ASTNode expr : seq.getExpressions()) {
                visitNode(expr);
            }
        } else if (node instanceof CallExpression call) {
            visitNode(call.getCallee());
            for (ASTNode arg : call.getArguments()) {
                visitNode(arg);
            }
        } else if (node instanceof NewExpression ne) {
            visitNode(ne.getCallee());
            for (ASTNode arg : ne.getArguments()) {
                visitNode(arg);
            }
        } else if (node instanceof MemberExpression mem) {
            visitNode(mem.getObject());
            if (mem.isComputed()) {
                visitNode(mem.getProperty());
            }
        } else if (node instanceof ArrayExpression arr) {
            for (ASTNode elem : arr.getElements()) {
                visitNode(elem);
            }
        } else if (node instanceof ObjectExpression obj) {
            for (ASTNode prop : obj.getProperties()) {
                visitNode(prop);
            }
        } else if (node instanceof Property prop) {
            if (prop.isComputed()) {
                visitNode(prop.getKey());
            }
            visitNode(prop.getValue());
        } else if (node instanceof SpreadElement spread) {
            visitNode(spread.getArgument());
        } else if (node instanceof AwaitExpression aw) {
            visitNode(aw.getArgument());
        } else if (node instanceof YieldExpression yld) {
            visitNode(yld.getArgument());
        } else if (node instanceof TemplateLiteral tpl) {
            for (ASTNode expr : tpl.getExpressions()) {
                visitNode(expr);
            }
        } else if (node instanceof TaggedTemplateExpression tagged) {
            visitNode(tagged.getTag());
            visitNode(tagged.getQuasi());
        } else if (node instanceof ImportExpression imp) {
            visitNode(imp.getSource());
            visitNode(imp.getOptions());
        } else if (node instanceof ExportNamedDeclaration exp) {
            if (exp.getDeclaration() != null) {
                visitNode(exp.getDeclaration());
            } else if (exp.getSource() == null) {
                for (ASTNode spec : exp.getSpecifiers()) {
                    if (spec instanceof ExportSpecifier es && es.getLocal() instanceof Identifier id) {
                        checkLookup(id);
                    }
                }
            }
        } else if (node instanceof ExportDefaultDeclaration expDef) {
            visitNode(expDef.getDeclaration());
        } else if (node instanceof Identifier id) {
            checkLookup(id);
        } else if (node instanceof ArrayPattern arrPat) {
            for (ASTNode elem : arrPat.getElements()) {
                visitNode(elem);
            }
        } else if (node instanceof ObjectPattern objPat) {
            for (ASTNode prop : objPat.getProperties()) {
                visitNode(prop);
            }
        } else if (node instanceof AssignmentPattern assignPat) {
            visitNode(assignPat.getLeft());
            visitNode(assignPat.getRight());
        } else if (node instanceof RestElement rest) {
            visitNode(rest.getArgument());
        } else if (node instanceof Literal
                || node instanceof PrivateIdentifier
                || node instanceof ThisExpression
                || node instanceof Super
                || node instanceof MetaProperty
                || node instanceof TemplateElement
                || node instanceof EmptyStatement
                || node instanceof DebuggerStatement
                || node instanceof BreakStatement
                || node instanceof ContinueStatement
                || node instanceof ImportDeclaration
                || node instanceof ExportAllDeclaration) {
            // Leaf or non-referencing nodes require no identifier lookup
        }
    }
}
