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
import ast.expr.LogicalExpression;
import ast.expr.MemberExpression;
import ast.expr.NewExpression;
import ast.expr.ObjectExpression;
import ast.expr.Property;
import ast.expr.SequenceExpression;
import ast.expr.SpreadElement;
import ast.expr.TaggedTemplateExpression;
import ast.expr.TemplateLiteral;
import ast.expr.UnaryExpression;
import ast.expr.UpdateExpression;
import ast.expr.YieldExpression;
import ast.module.ExportDefaultDeclaration;
import ast.module.ExportNamedDeclaration;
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
import ast.stmt.DoWhileStatement;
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
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SemanticLinter {

    public record LintError(int line, int column, String rule, String message) {
        public String format() {
            return String.format("Lint error at line %d, col %d [%s]: %s", line, column, rule, message);
        }
    }

    private final Deque<Map<String, Boolean>> scopes = new ArrayDeque<>();
    private final Deque<Map<String, Boolean>> functionScopes = new ArrayDeque<>();
    private final List<LintError> errors = new ArrayList<>();

    private int functionDepth;
    private int loopDepth;
    private int switchDepth;
    private boolean inAsyncFunction;
    private boolean inGeneratorFunction;
    private Set<String> activeLabels = new HashSet<>();
    private Set<String> activeLoopLabels = new HashSet<>();

    public List<LintError> lint(ASTNode root) {
        scopes.clear();
        functionScopes.clear();
        errors.clear();
        functionDepth = 0;
        loopDepth = 0;
        switchDepth = 0;
        inAsyncFunction = false;
        inGeneratorFunction = false;
        activeLabels = new HashSet<>();
        activeLoopLabels = new HashSet<>();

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

    public List<LintError> getErrors() {
        return Collections.unmodifiableList(errors);
    }

    public void printErrors(PrintStream out) {
        out.printf("Lint Errors: %d%n", errors.size());
        for (LintError error : errors) {
            out.println(error.format());
        }
    }

    private void report(ASTNode node, String rule, String message) {
        int line = node != null ? node.getLine() : 0;
        int col = node != null ? node.getColumn() : 0;
        errors.add(new LintError(line, col, rule, message));
    }

    private void pushFunctionScope() {
        Map<String, Boolean> scope = new HashMap<>();
        scopes.push(scope);
        functionScopes.push(scope);
    }

    private void popFunctionScope() {
        scopes.pop();
        functionScopes.pop();
    }

    private void pushBlockScope() {
        scopes.push(new HashMap<>());
    }

    private void popBlockScope() {
        scopes.pop();
    }

    private void declareBinding(Identifier id, boolean isConst, boolean functionScoped) {
        if (id == null) {
            return;
        }
        Map<String, Boolean> target = functionScoped ? functionScopes.peek() : scopes.peek();
        if (target != null) {
            target.put(id.getName(), isConst);
        }
    }

    private void declarePattern(ASTNode pattern, boolean isConst, boolean functionScoped) {
        if (pattern == null) {
            return;
        }
        if (pattern instanceof Identifier id) {
            declareBinding(id, isConst, functionScoped);
        } else if (pattern instanceof AssignmentPattern ap) {
            visitNode(ap.getRight());
            declarePattern(ap.getLeft(), isConst, functionScoped);
        } else if (pattern instanceof RestElement rest) {
            declarePattern(rest.getArgument(), isConst, functionScoped);
        } else if (pattern instanceof ArrayPattern arr) {
            for (ASTNode elem : arr.getElements()) {
                declarePattern(elem, isConst, functionScoped);
            }
        } else if (pattern instanceof ObjectPattern obj) {
            for (ASTNode prop : obj.getProperties()) {
                if (prop instanceof Property p) {
                    if (p.isComputed()) {
                        visitNode(p.getKey());
                    }
                    declarePattern(p.getValue(), isConst, functionScoped);
                } else {
                    declarePattern(prop, isConst, functionScoped);
                }
            }
        }
    }

    private boolean isConstBinding(String name) {
        for (Map<String, Boolean> scope : scopes) {
            if (scope.containsKey(name)) {
                return Boolean.TRUE.equals(scope.get(name));
            }
        }
        return false;
    }

    private void checkAssignmentTarget(ASTNode target) {
        if (target == null) {
            return;
        }
        if (target instanceof Identifier id) {
            if (isConstBinding(id.getName())) {
                report(id, "no-const-assign", "Assignment to constant variable '" + id.getName() + "'.");
            }
        } else if (target instanceof ArrayPattern arr) {
            for (ASTNode elem : arr.getElements()) {
                checkAssignmentTarget(elem);
            }
        } else if (target instanceof ObjectPattern obj) {
            for (ASTNode prop : obj.getProperties()) {
                if (prop instanceof Property p) {
                    if (p.isComputed()) {
                        visitNode(p.getKey());
                    }
                    checkAssignmentTarget(p.getValue());
                } else if (prop instanceof RestElement rest) {
                    checkAssignmentTarget(rest.getArgument());
                }
            }
        } else if (target instanceof AssignmentPattern ap) {
            visitNode(ap.getRight());
            checkAssignmentTarget(ap.getLeft());
        } else if (target instanceof RestElement rest) {
            checkAssignmentTarget(rest.getArgument());
        } else if (target instanceof ArrayExpression arrExpr) {
            for (ASTNode elem : arrExpr.getElements()) {
                if (elem instanceof SpreadElement spread) {
                    checkAssignmentTarget(spread.getArgument());
                } else {
                    checkAssignmentTarget(elem);
                }
            }
        } else if (target instanceof ObjectExpression objExpr) {
            for (ASTNode prop : objExpr.getProperties()) {
                if (prop instanceof Property p) {
                    if (p.isComputed()) {
                        visitNode(p.getKey());
                    }
                    checkAssignmentTarget(p.getValue());
                } else if (prop instanceof SpreadElement spread) {
                    checkAssignmentTarget(spread.getArgument());
                }
            }
        } else {
            visitNode(target);
        }
    }

    private void visitVariableDeclaration(VariableDeclaration decl, boolean allowUninitializedConst) {
        String kind = decl.getKind();
        boolean isConst = "const".equals(kind);
        boolean isVar = "var".equals(kind);

        for (ASTNode item : decl.getDeclarations()) {
            if (item instanceof VariableDeclarator vd) {
                if (isConst && !allowUninitializedConst && vd.getInit() == null) {
                    String desc = vd.getId() instanceof Identifier id
                            ? "'" + id.getName() + "'"
                            : "destructuring pattern";
                    report(vd, "const-init", "Missing initializer in const declaration " + desc + ".");
                }
                ASTNode init = vd.getInit();
                boolean deferredInit = init instanceof FunctionExpression
                        || init instanceof ArrowFunctionExpression
                        || init instanceof ClassExpression;
                if (deferredInit) {
                    declarePattern(vd.getId(), isConst, isVar);
                    visitNode(init);
                } else {
                    visitNode(init);
                    declarePattern(vd.getId(), isConst, isVar);
                }
            }
        }
    }

    private void visitFunctionLike(
            ASTNode id,
            List<ASTNode> params,
            ASTNode body,
            boolean isAsync,
            boolean isGenerator,
            boolean declareIdInside
    ) {
        int prevFuncDepth = functionDepth;
        int prevLoopDepth = loopDepth;
        int prevSwitchDepth = switchDepth;
        boolean prevAsync = inAsyncFunction;
        boolean prevGen = inGeneratorFunction;
        Set<String> prevLabels = activeLabels;
        Set<String> prevLoopLabels = activeLoopLabels;

        functionDepth = prevFuncDepth + 1;
        loopDepth = 0;
        switchDepth = 0;
        inAsyncFunction = isAsync;
        inGeneratorFunction = isGenerator;
        activeLabels = new HashSet<>();
        activeLoopLabels = new HashSet<>();

        pushFunctionScope();
        if (declareIdInside && id instanceof Identifier fnId) {
            declareBinding(fnId, false, false);
        }
        for (ASTNode param : params) {
            declarePattern(param, false, false);
        }
        if (body instanceof BlockStatement block) {
            visitStatements(block.getBody());
        } else {
            visitNode(body);
        }
        popFunctionScope();

        functionDepth = prevFuncDepth;
        loopDepth = prevLoopDepth;
        switchDepth = prevSwitchDepth;
        inAsyncFunction = prevAsync;
        inGeneratorFunction = prevGen;
        activeLabels = prevLabels;
        activeLoopLabels = prevLoopLabels;
    }

    private void visitStatements(List<ASTNode> statements) {
        for (ASTNode stmt : statements) {
            if (stmt instanceof FunctionDeclaration fn && fn.getId() instanceof Identifier id) {
                declareBinding(id, false, false);
            } else if (stmt instanceof ImportDeclaration imp) {
                declareImports(imp);
            }
        }
        for (ASTNode stmt : statements) {
            visitNode(stmt);
        }
    }

    private void declareImports(ImportDeclaration imp) {
        for (ASTNode spec : imp.getSpecifiers()) {
            if (spec instanceof ImportSpecifier is && is.getLocal() instanceof Identifier id) {
                declareBinding(id, true, false);
            } else if (spec instanceof ImportDefaultSpecifier ids && ids.getLocal() instanceof Identifier id) {
                declareBinding(id, true, false);
            } else if (spec instanceof ImportNamespaceSpecifier ins && ins.getLocal() instanceof Identifier id) {
                declareBinding(id, true, false);
            }
        }
    }

    private static boolean isLoopNode(ASTNode node) {
        return node instanceof ForStatement
                || node instanceof ForInStatement
                || node instanceof ForOfStatement
                || node instanceof WhileStatement
                || node instanceof DoWhileStatement;
    }

    private void visitNode(ASTNode node) {
        if (node == null) {
            return;
        }

        if (node instanceof Program prog) {
            pushFunctionScope();
            visitStatements(prog.getBody());
            popFunctionScope();
        } else if (node instanceof BlockStatement block) {
            pushBlockScope();
            visitStatements(block.getBody());
            popBlockScope();
        } else if (node instanceof VariableDeclaration vd) {
            visitVariableDeclaration(vd, false);
        } else if (node instanceof FunctionDeclaration fn) {
            if (fn.getId() instanceof Identifier id) {
                declareBinding(id, false, false);
            }
            visitFunctionLike(fn.getId(), fn.getParams(), fn.getBody(), fn.isAsync(), fn.isGenerator(), false);
        } else if (node instanceof FunctionExpression fn) {
            visitFunctionLike(fn.getId(), fn.getParams(), fn.getBody(), fn.isAsync(), fn.isGenerator(), true);
        } else if (node instanceof ArrowFunctionExpression arrow) {
            visitFunctionLike(null, arrow.getParams(), arrow.getBody(), arrow.isAsync(), false, false);
        } else if (node instanceof ClassDeclaration cls) {
            if (cls.getId() instanceof Identifier id) {
                declareBinding(id, false, false);
            }
            visitNode(cls.getSuperClass());
            visitNode(cls.getBody());
        } else if (node instanceof ClassExpression cls) {
            visitNode(cls.getSuperClass());
            if (cls.getId() instanceof Identifier id) {
                pushBlockScope();
                declareBinding(id, false, false);
                visitNode(cls.getBody());
                popBlockScope();
            } else {
                visitNode(cls.getBody());
            }
        } else if (node instanceof ClassBody body) {
            for (ASTNode elem : body.getBody()) {
                visitNode(elem);
            }
        } else if (node instanceof MethodDefinition md) {
            if (md.isComputed()) {
                visitNode(md.getKey());
            }
            visitNode(md.getValue());
        } else if (node instanceof PropertyDefinition pd) {
            if (pd.isComputed()) {
                visitNode(pd.getKey());
            }
            visitNode(pd.getValue());
        } else if (node instanceof StaticBlock sb) {
            int prevFunc = functionDepth;
            int prevLoop = loopDepth;
            int prevSwitch = switchDepth;
            boolean prevAsync = inAsyncFunction;
            boolean prevGen = inGeneratorFunction;
            Set<String> prevLabels = activeLabels;
            Set<String> prevLoopLabels = activeLoopLabels;

            functionDepth = 0;
            loopDepth = 0;
            switchDepth = 0;
            inAsyncFunction = false;
            inGeneratorFunction = false;
            activeLabels = new HashSet<>();
            activeLoopLabels = new HashSet<>();

            pushFunctionScope();
            visitStatements(sb.getBody());
            popFunctionScope();

            functionDepth = prevFunc;
            loopDepth = prevLoop;
            switchDepth = prevSwitch;
            inAsyncFunction = prevAsync;
            inGeneratorFunction = prevGen;
            activeLabels = prevLabels;
            activeLoopLabels = prevLoopLabels;
        } else if (node instanceof ReturnStatement ret) {
            if (functionDepth == 0) {
                report(ret, "illegal-return", "'return' statement outside of function.");
            }
            visitNode(ret.getArgument());
        } else if (node instanceof BreakStatement brk) {
            if (brk.getLabel() == null) {
                if (loopDepth == 0 && switchDepth == 0) {
                    report(brk, "illegal-break", "'break' statement outside of loop or switch.");
                }
            } else if (brk.getLabel() instanceof Identifier lbl && !activeLabels.contains(lbl.getName())) {
                report(brk, "illegal-break", "'break' label '" + lbl.getName() + "' is not an enclosing statement.");
            }
        } else if (node instanceof ContinueStatement cont) {
            if (cont.getLabel() == null) {
                if (loopDepth == 0) {
                    report(cont, "illegal-continue", "'continue' statement outside of loop.");
                }
            } else if (cont.getLabel() instanceof Identifier lbl && !activeLoopLabels.contains(lbl.getName())) {
                report(cont, "illegal-continue", "'continue' label '" + lbl.getName() + "' is not an enclosing loop.");
            }
        } else if (node instanceof LabeledStatement ls) {
            String name = ls.getLabel() instanceof Identifier id ? id.getName() : null;
            boolean addedLabel = name != null && activeLabels.add(name);
            boolean addedLoopLabel = name != null && isLoopNode(ls.getBody()) && activeLoopLabels.add(name);
            visitNode(ls.getBody());
            if (addedLoopLabel) {
                activeLoopLabels.remove(name);
            }
            if (addedLabel) {
                activeLabels.remove(name);
            }
        } else if (node instanceof AwaitExpression aw) {
            if (!inAsyncFunction) {
                report(aw, "await-outside-async", "'await' expression is only allowed within an async function.");
            }
            visitNode(aw.getArgument());
        } else if (node instanceof YieldExpression yld) {
            if (!inGeneratorFunction) {
                report(yld, "yield-outside-generator", "'yield' expression is only allowed within a generator function.");
            }
            visitNode(yld.getArgument());
        } else if (node instanceof ForStatement fs) {
            pushBlockScope();
            visitNode(fs.getInit());
            visitNode(fs.getTest());
            visitNode(fs.getUpdate());
            loopDepth++;
            visitNode(fs.getBody());
            loopDepth--;
            popBlockScope();
        } else if (node instanceof ForInStatement fi) {
            pushBlockScope();
            visitNode(fi.getRight());
            if (fi.getLeft() instanceof VariableDeclaration vd) {
                visitVariableDeclaration(vd, true);
            } else {
                checkAssignmentTarget(fi.getLeft());
            }
            loopDepth++;
            visitNode(fi.getBody());
            loopDepth--;
            popBlockScope();
        } else if (node instanceof ForOfStatement fo) {
            if (fo.isAwait() && !inAsyncFunction) {
                report(fo, "await-outside-async", "'for await...of' is only allowed within an async function.");
            }
            pushBlockScope();
            visitNode(fo.getRight());
            if (fo.getLeft() instanceof VariableDeclaration vd) {
                visitVariableDeclaration(vd, true);
            } else {
                checkAssignmentTarget(fo.getLeft());
            }
            loopDepth++;
            visitNode(fo.getBody());
            loopDepth--;
            popBlockScope();
        } else if (node instanceof WhileStatement ws) {
            visitNode(ws.getTest());
            loopDepth++;
            visitNode(ws.getBody());
            loopDepth--;
        } else if (node instanceof DoWhileStatement ds) {
            loopDepth++;
            visitNode(ds.getBody());
            loopDepth--;
            visitNode(ds.getTest());
        } else if (node instanceof SwitchStatement sw) {
            visitNode(sw.getDiscriminant());
            pushBlockScope();
            switchDepth++;
            for (ASTNode c : sw.getCases()) {
                visitNode(c);
            }
            switchDepth--;
            popBlockScope();
        } else if (node instanceof SwitchCase sc) {
            visitNode(sc.getTest());
            for (ASTNode stmt : sc.getConsequent()) {
                visitNode(stmt);
            }
        } else if (node instanceof IfStatement ifs) {
            visitNode(ifs.getTest());
            visitNode(ifs.getConsequent());
            visitNode(ifs.getAlternate());
        } else if (node instanceof TryStatement ts) {
            visitNode(ts.getBlock());
            visitNode(ts.getHandler());
            visitNode(ts.getFinalizer());
        } else if (node instanceof CatchClause cc) {
            pushBlockScope();
            declarePattern(cc.getParam(), false, false);
            if (cc.getBody() instanceof BlockStatement block) {
                visitStatements(block.getBody());
            } else {
                visitNode(cc.getBody());
            }
            popBlockScope();
        } else if (node instanceof WithStatement ws) {
            visitNode(ws.getObject());
            visitNode(ws.getBody());
        } else if (node instanceof ExpressionStatement es) {
            visitNode(es.getExpression());
        } else if (node instanceof ThrowStatement ts) {
            visitNode(ts.getArgument());
        } else if (node instanceof AssignmentExpression ae) {
            checkAssignmentTarget(ae.getLeft());
            visitNode(ae.getRight());
        } else if (node instanceof UpdateExpression ue) {
            checkAssignmentTarget(ue.getArgument());
        } else if (node instanceof BinaryExpression be) {
            visitNode(be.getLeft());
            visitNode(be.getRight());
        } else if (node instanceof LogicalExpression le) {
            visitNode(le.getLeft());
            visitNode(le.getRight());
        } else if (node instanceof UnaryExpression ue) {
            visitNode(ue.getArgument());
        } else if (node instanceof ConditionalExpression ce) {
            visitNode(ce.getTest());
            visitNode(ce.getConsequent());
            visitNode(ce.getAlternate());
        } else if (node instanceof SequenceExpression se) {
            for (ASTNode expr : se.getExpressions()) {
                visitNode(expr);
            }
        } else if (node instanceof CallExpression ce) {
            visitNode(ce.getCallee());
            for (ASTNode arg : ce.getArguments()) {
                visitNode(arg);
            }
        } else if (node instanceof NewExpression ne) {
            visitNode(ne.getCallee());
            for (ASTNode arg : ne.getArguments()) {
                visitNode(arg);
            }
        } else if (node instanceof MemberExpression me) {
            visitNode(me.getObject());
            if (me.isComputed()) {
                visitNode(me.getProperty());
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
        } else if (node instanceof TemplateLiteral tpl) {
            for (ASTNode expr : tpl.getExpressions()) {
                visitNode(expr);
            }
        } else if (node instanceof TaggedTemplateExpression tagged) {
            visitNode(tagged.getTag());
            visitNode(tagged.getQuasi());
        } else if (node instanceof ImportExpression ie) {
            visitNode(ie.getSource());
            visitNode(ie.getOptions());
        } else if (node instanceof ExportNamedDeclaration exp) {
            visitNode(exp.getDeclaration());
        } else if (node instanceof ExportDefaultDeclaration expDef) {
            visitNode(expDef.getDeclaration());
        }
    }
}
