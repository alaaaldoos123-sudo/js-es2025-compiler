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
import generated.JSParser;
import generated.JSParserBaseVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ASTBuilderVisitor extends JSParserBaseVisitor<ASTNode> {

    private static final class NodeList extends ASTNode {
        private final List<ASTNode> nodes;

        NodeList(List<ASTNode> nodes) {
            this.nodes = nodes;
        }

        List<ASTNode> getNodes() {
            return nodes;
        }

        @Override
        public String prettyPrint(String indent) {
            return formatList(indent, "nodes", nodes);
        }
    }

    private static final class TokenValue extends ASTNode {
        private final String text;

        TokenValue(String text) {
            this.text = text;
        }

        String getText() {
            return text;
        }

        @Override
        public String prettyPrint(String indent) {
            return text;
        }
    }

    private static final class MemberStep extends ASTNode {
        private final ASTNode property;
        private final boolean computed;

        MemberStep(ASTNode property, boolean computed) {
            this.property = property;
            this.computed = computed;
        }

        ASTNode getProperty() {
            return property;
        }

        boolean isComputed() {
            return computed;
        }

        @Override
        public String prettyPrint(String indent) {
            return property.prettyPrint(indent);
        }
    }

    private static <T extends ASTNode> T locate(T node, ParserRuleContext ctx) {
        if (ctx != null && ctx.getStart() != null) {
            Token start = ctx.getStart();
            node.withLocation(start.getLine(), start.getCharPositionInLine() + 1);
        }
        return node;
    }

    private static <T extends ASTNode> T locate(T node, Token token) {
        if (token != null) {
            node.withLocation(token.getLine(), token.getCharPositionInLine() + 1);
        }
        return node;
    }

    private List<ASTNode> visitNodeList(ParserRuleContext ctx) {
        if (ctx == null) {
            return Collections.emptyList();
        }
        ASTNode result = visit(ctx);
        if (result instanceof NodeList list) {
            return list.getNodes();
        }
        return result == null ? Collections.emptyList() : List.of(result);
    }

    private String visitTokenValue(ParserRuleContext ctx) {
        ASTNode result = visit(ctx);
        if (result instanceof TokenValue value) {
            return value.getText();
        }
        return ctx.getText();
    }

    private static boolean isComputedPropertyName(JSParser.PropertyNameContext ctx) {
        return ctx instanceof JSParser.PropNameComputedContext;
    }

    private static boolean isComputedClassElementName(JSParser.ClassElementNameContext ctx) {
        return ctx instanceof JSParser.ClassElemNameComputedContext;
    }

    private static Literal createStringLiteral(Token token) {
        String raw = token.getText();
        String cooked = unescapeString(raw);
        return locate(new Literal(cooked, raw), token);
    }

    private static PrivateIdentifier createPrivateIdentifier(Token token) {
        String raw = token.getText();
        String name = raw.startsWith("#") ? raw.substring(1) : raw;
        return locate(new PrivateIdentifier(name), token);
    }

    private static String unescapeString(String raw) {
        if (raw == null || raw.length() < 2) {
            return raw;
        }
        String inner = raw.substring(1, raw.length() - 1);
        return unescapeContent(inner);
    }

    private static String unescapeContent(String inner) {
        StringBuilder sb = new StringBuilder(inner.length());
        for (int i = 0; i < inner.length(); i++) {
            char ch = inner.charAt(i);
            if (ch == '\\' && i + 1 < inner.length()) {
                char next = inner.charAt(++i);
                switch (next) {
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'b' -> sb.append('\b');
                    case 'f' -> sb.append('\f');
                    case 'v' -> sb.append('\u000B');
                    case '0' -> sb.append('\0');
                    case '\\' -> sb.append('\\');
                    case '\'' -> sb.append('\'');
                    case '"' -> sb.append('"');
                    case '`' -> sb.append('`');
                    case '\r' -> {
                        if (i + 1 < inner.length() && inner.charAt(i + 1) == '\n') {
                            i++;
                        }
                    }
                    case '\n', '\u2028', '\u2029' -> {
                    }
                    default -> sb.append(next);
                }
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }

    private static Object parseIntegerValue(String raw, int radix) {
        String cleaned = raw.replace("_", "");
        if (radix != 10 && cleaned.length() > 2) {
            cleaned = cleaned.substring(2);
        }
        try {
            return Long.parseLong(cleaned, radix);
        } catch (NumberFormatException ex) {
            return new BigInteger(cleaned, radix);
        }
    }

    private static Object parseFloatValue(String raw) {
        String cleaned = raw.replace("_", "");
        try {
            return Double.parseDouble(cleaned);
        } catch (NumberFormatException ex) {
            return cleaned;
        }
    }

    private static Object parseBigIntValue(String raw) {
        String cleaned = raw.replace("_", "");
        if (cleaned.endsWith("n") || cleaned.endsWith("N")) {
            cleaned = cleaned.substring(0, cleaned.length() - 1);
        }
        if (cleaned.startsWith("0x") || cleaned.startsWith("0X")) {
            return new BigInteger(cleaned.substring(2), 16);
        }
        if (cleaned.startsWith("0o") || cleaned.startsWith("0O")) {
            return new BigInteger(cleaned.substring(2), 8);
        }
        if (cleaned.startsWith("0b") || cleaned.startsWith("0B")) {
            return new BigInteger(cleaned.substring(2), 2);
        }
        return new BigInteger(cleaned, 10);
    }

    // ==================== Program & Statements ====================

    @Override
    public ASTNode visitProgram(JSParser.ProgramContext ctx) {
        List<ASTNode> body = new ArrayList<>();
        for (JSParser.StatementContext stmtCtx : ctx.statement()) {
            body.add(visit(stmtCtx));
        }
        return locate(new Program(body), ctx);
    }

    @Override
    public ASTNode visitStmtBlock(JSParser.StmtBlockContext ctx) {
        return visit(ctx.blockStmt());
    }

    @Override
    public ASTNode visitStmtVariable(JSParser.StmtVariableContext ctx) {
        return visit(ctx.varStmt());
    }

    @Override
    public ASTNode visitStmtEmpty(JSParser.StmtEmptyContext ctx) {
        return visit(ctx.emptyStmt());
    }

    @Override
    public ASTNode visitStmtIf(JSParser.StmtIfContext ctx) {
        return visit(ctx.ifStmt());
    }

    @Override
    public ASTNode visitStmtSwitch(JSParser.StmtSwitchContext ctx) {
        return visit(ctx.switchStmt());
    }

    @Override
    public ASTNode visitStmtFor(JSParser.StmtForContext ctx) {
        return visit(ctx.forStmt());
    }

    @Override
    public ASTNode visitStmtWhile(JSParser.StmtWhileContext ctx) {
        return visit(ctx.whileStmt());
    }

    @Override
    public ASTNode visitStmtDoWhile(JSParser.StmtDoWhileContext ctx) {
        return visit(ctx.doWhileStmt());
    }

    @Override
    public ASTNode visitStmtWith(JSParser.StmtWithContext ctx) {
        return visit(ctx.withStmt());
    }

    @Override
    public ASTNode visitStmtContinue(JSParser.StmtContinueContext ctx) {
        return visit(ctx.continueStmt());
    }

    @Override
    public ASTNode visitStmtBreak(JSParser.StmtBreakContext ctx) {
        return visit(ctx.breakStmt());
    }

    @Override
    public ASTNode visitStmtReturn(JSParser.StmtReturnContext ctx) {
        return visit(ctx.returnStmt());
    }

    @Override
    public ASTNode visitStmtThrow(JSParser.StmtThrowContext ctx) {
        return visit(ctx.throwStmt());
    }

    @Override
    public ASTNode visitStmtTry(JSParser.StmtTryContext ctx) {
        return visit(ctx.tryStmt());
    }

    @Override
    public ASTNode visitStmtDebugger(JSParser.StmtDebuggerContext ctx) {
        return visit(ctx.debuggerStmt());
    }

    @Override
    public ASTNode visitStmtFunction(JSParser.StmtFunctionContext ctx) {
        return visit(ctx.funcDecl());
    }

    @Override
    public ASTNode visitStmtClass(JSParser.StmtClassContext ctx) {
        return visit(ctx.classDecl());
    }

    @Override
    public ASTNode visitStmtImport(JSParser.StmtImportContext ctx) {
        return visit(ctx.importDecl());
    }

    @Override
    public ASTNode visitStmtExport(JSParser.StmtExportContext ctx) {
        return visit(ctx.exportDecl());
    }

    @Override
    public ASTNode visitStmtLabeled(JSParser.StmtLabeledContext ctx) {
        return visit(ctx.labeledStmt());
    }

    @Override
    public ASTNode visitStmtExpression(JSParser.StmtExpressionContext ctx) {
        return visit(ctx.exprStmt());
    }

    @Override
    public ASTNode visitBlockStatement(JSParser.BlockStatementContext ctx) {
        List<ASTNode> body = new ArrayList<>();
        for (JSParser.StatementContext stmtCtx : ctx.statement()) {
            body.add(visit(stmtCtx));
        }
        return locate(new BlockStatement(body), ctx);
    }

    @Override
    public ASTNode visitEmptyStatement(JSParser.EmptyStatementContext ctx) {
        return locate(new EmptyStatement(), ctx);
    }

    @Override
    public ASTNode visitExpressionStatement(JSParser.ExpressionStatementContext ctx) {
        ASTNode expr = visit(ctx.expressionSequence());
        return locate(new ExpressionStatement(expr), ctx);
    }

    @Override
    public ASTNode visitLabeledStatement(JSParser.LabeledStatementContext ctx) {
        ASTNode label = visit(ctx.label);
        ASTNode body = visit(ctx.body);
        return locate(new LabeledStatement(label, body), ctx);
    }

    // ==================== Variables & Destructuring Patterns ====================

    @Override
    public ASTNode visitVarStatement(JSParser.VarStatementContext ctx) {
        return visit(ctx.varDecl());
    }

    @Override
    public ASTNode visitVariableDeclaration(JSParser.VariableDeclarationContext ctx) {
        String kind = visitTokenValue(ctx.varModifier());
        List<ASTNode> declarations = visitNodeList(ctx.varDeclaratorList());
        return locate(new VariableDeclaration(kind, declarations), ctx);
    }

    @Override
    public ASTNode visitVariableModifier(JSParser.VariableModifierContext ctx) {
        return locate(new TokenValue(ctx.kind.getText()), ctx);
    }

    @Override
    public ASTNode visitVariableDeclaratorList(JSParser.VariableDeclaratorListContext ctx) {
        List<ASTNode> declarators = new ArrayList<>();
        for (JSParser.VarDeclaratorContext declCtx : ctx.varDeclarator()) {
            declarators.add(visit(declCtx));
        }
        return locate(new NodeList(declarators), ctx);
    }

    @Override
    public ASTNode visitVariableDeclarator(JSParser.VariableDeclaratorContext ctx) {
        ASTNode id = visit(ctx.id);
        ASTNode init = ctx.init != null ? visit(ctx.init) : null;
        return locate(new VariableDeclarator(id, init), ctx);
    }

    @Override
    public ASTNode visitBindingIdent(JSParser.BindingIdentContext ctx) {
        return visit(ctx.ident());
    }

    @Override
    public ASTNode visitBindingArray(JSParser.BindingArrayContext ctx) {
        return visit(ctx.arrayBindingPat());
    }

    @Override
    public ASTNode visitBindingObject(JSParser.BindingObjectContext ctx) {
        return visit(ctx.objectBindingPat());
    }

    @Override
    public ASTNode visitArrayPattern(JSParser.ArrayPatternContext ctx) {
        List<ASTNode> elements = new ArrayList<>();
        for (JSParser.ArrayBindingItemContext itemCtx : ctx.items) {
            elements.add(visit(itemCtx));
        }
        if (ctx.tail != null) {
            elements.add(visit(ctx.tail));
        }
        return locate(new ArrayPattern(elements), ctx);
    }

    @Override
    public ASTNode visitArrayBindingElem(JSParser.ArrayBindingElemContext ctx) {
        return visit(ctx.elem);
    }

    @Override
    public ASTNode visitArrayBindingHole(JSParser.ArrayBindingHoleContext ctx) {
        return null;
    }

    @Override
    public ASTNode visitArrayBindingTailElem(JSParser.ArrayBindingTailElemContext ctx) {
        return visit(ctx.bindingElement());
    }

    @Override
    public ASTNode visitArrayBindingTailRest(JSParser.ArrayBindingTailRestContext ctx) {
        return visit(ctx.restBindingElem());
    }

    @Override
    public ASTNode visitObjectPatternEmpty(JSParser.ObjectPatternEmptyContext ctx) {
        return locate(new ObjectPattern(Collections.emptyList()), ctx);
    }

    @Override
    public ASTNode visitObjectPatternProps(JSParser.ObjectPatternPropsContext ctx) {
        List<ASTNode> props = new ArrayList<>();
        for (JSParser.BindingPropertyContext propCtx : ctx.props) {
            props.add(visit(propCtx));
        }
        return locate(new ObjectPattern(props), ctx);
    }

    @Override
    public ASTNode visitObjectPatternRest(JSParser.ObjectPatternRestContext ctx) {
        List<ASTNode> props = new ArrayList<>();
        for (JSParser.BindingPropertyContext propCtx : ctx.props) {
            props.add(visit(propCtx));
        }
        props.add(visit(ctx.rest));
        return locate(new ObjectPattern(props), ctx);
    }

    @Override
    public ASTNode visitBindingPropKeyValue(JSParser.BindingPropKeyValueContext ctx) {
        ASTNode key = visit(ctx.key);
        ASTNode value = visit(ctx.val);
        boolean computed = isComputedPropertyName(ctx.key);
        return locate(new Property(key, value, "init", false, false, computed), ctx);
    }

    @Override
    public ASTNode visitBindingPropShorthand(JSParser.BindingPropShorthandContext ctx) {
        ASTNode key = visit(ctx.id);
        ASTNode value;
        if (ctx.defaultVal != null) {
            ASTNode target = visit(ctx.id);
            ASTNode defVal = visit(ctx.defaultVal);
            value = locate(new AssignmentPattern(target, defVal), ctx);
        } else {
            value = visit(ctx.id);
        }
        return locate(new Property(key, value, "init", false, true, false), ctx);
    }

    @Override
    public ASTNode visitBindingElem(JSParser.BindingElemContext ctx) {
        ASTNode target = visit(ctx.target);
        if (ctx.defaultVal != null) {
            ASTNode defVal = visit(ctx.defaultVal);
            return locate(new AssignmentPattern(target, defVal), ctx);
        }
        return target;
    }

    @Override
    public ASTNode visitRestElement(JSParser.RestElementContext ctx) {
        ASTNode arg = visit(ctx.arg);
        return locate(new RestElement(arg), ctx);
    }

    // ==================== Control Flow & Error Handling ====================

    @Override
    public ASTNode visitIfStatement(JSParser.IfStatementContext ctx) {
        ASTNode test = visit(ctx.test);
        ASTNode consequent = visit(ctx.consequent);
        ASTNode alternate = ctx.alternate != null ? visit(ctx.alternate) : null;
        return locate(new IfStatement(test, consequent, alternate), ctx);
    }

    @Override
    public ASTNode visitSwitchStatement(JSParser.SwitchStatementContext ctx) {
        ASTNode discriminant = visit(ctx.disc);
        List<ASTNode> cases = new ArrayList<>();
        for (JSParser.CaseClauseContext c : ctx.before) {
            cases.add(visit(c));
        }
        if (ctx.def != null) {
            cases.add(visit(ctx.def));
        }
        for (JSParser.CaseClauseContext c : ctx.after) {
            cases.add(visit(c));
        }
        return locate(new SwitchStatement(discriminant, cases), ctx);
    }

    @Override
    public ASTNode visitSwitchCaseClause(JSParser.SwitchCaseClauseContext ctx) {
        ASTNode test = visit(ctx.test);
        List<ASTNode> consequent = new ArrayList<>();
        for (JSParser.StatementContext stmtCtx : ctx.consequent) {
            consequent.add(visit(stmtCtx));
        }
        return locate(new SwitchCase(test, consequent), ctx);
    }

    @Override
    public ASTNode visitSwitchDefaultClause(JSParser.SwitchDefaultClauseContext ctx) {
        List<ASTNode> consequent = new ArrayList<>();
        for (JSParser.StatementContext stmtCtx : ctx.consequent) {
            consequent.add(visit(stmtCtx));
        }
        return locate(new SwitchCase(null, consequent), ctx);
    }

    @Override
    public ASTNode visitForAwaitOfStatement(JSParser.ForAwaitOfStatementContext ctx) {
        ASTNode left = visit(ctx.left);
        ASTNode right = visit(ctx.right);
        ASTNode body = visit(ctx.body);
        return locate(new ForOfStatement(left, right, body, true), ctx);
    }

    @Override
    public ASTNode visitForInStatement(JSParser.ForInStatementContext ctx) {
        ASTNode left = visit(ctx.left);
        ASTNode right = visit(ctx.right);
        ASTNode body = visit(ctx.body);
        return locate(new ForInStatement(left, right, body), ctx);
    }

    @Override
    public ASTNode visitForOfStatement(JSParser.ForOfStatementContext ctx) {
        ASTNode left = visit(ctx.left);
        ASTNode right = visit(ctx.right);
        ASTNode body = visit(ctx.body);
        return locate(new ForOfStatement(left, right, body, false), ctx);
    }

    @Override
    public ASTNode visitForVarStatement(JSParser.ForVarStatementContext ctx) {
        ASTNode init = ctx.init != null ? visit(ctx.init) : null;
        ASTNode test = ctx.test != null ? visit(ctx.test) : null;
        ASTNode update = ctx.update != null ? visit(ctx.update) : null;
        ASTNode body = visit(ctx.body);
        return locate(new ForStatement(init, test, update, body), ctx);
    }

    @Override
    public ASTNode visitForExprStatement(JSParser.ForExprStatementContext ctx) {
        ASTNode init = visit(ctx.init);
        ASTNode test = ctx.test != null ? visit(ctx.test) : null;
        ASTNode update = ctx.update != null ? visit(ctx.update) : null;
        ASTNode body = visit(ctx.body);
        return locate(new ForStatement(init, test, update, body), ctx);
    }

    @Override
    public ASTNode visitForTargetVarDecl(JSParser.ForTargetVarDeclContext ctx) {
        String kind = visitTokenValue(ctx.varModifier());
        ASTNode pattern = visit(ctx.bindingPattern());
        VariableDeclarator declarator = locate(new VariableDeclarator(pattern, null), ctx.bindingPattern());
        return locate(new VariableDeclaration(kind, List.of(declarator)), ctx);
    }

    @Override
    public ASTNode visitForTargetPattern(JSParser.ForTargetPatternContext ctx) {
        return visit(ctx.bindingPattern());
    }

    @Override
    public ASTNode visitForTargetMember(JSParser.ForTargetMemberContext ctx) {
        ASTNode current = visit(ctx.base);
        for (JSParser.ForTargetStepContext stepCtx : ctx.steps) {
            MemberStep step = (MemberStep) visit(stepCtx);
            current = locate(new MemberExpression(current, step.getProperty(), step.isComputed(), false), stepCtx);
        }
        return current;
    }

    @Override
    public ASTNode visitForTargetParen(JSParser.ForTargetParenContext ctx) {
        return visit(ctx.expressionSequence());
    }

    @Override
    public ASTNode visitForTargetBaseIdent(JSParser.ForTargetBaseIdentContext ctx) {
        return visit(ctx.ident());
    }

    @Override
    public ASTNode visitForTargetBaseThis(JSParser.ForTargetBaseThisContext ctx) {
        return locate(new ThisExpression(), ctx);
    }

    @Override
    public ASTNode visitForTargetBaseParen(JSParser.ForTargetBaseParenContext ctx) {
        return visit(ctx.expressionSequence());
    }

    @Override
    public ASTNode visitForTargetDotStep(JSParser.ForTargetDotStepContext ctx) {
        ASTNode prop = visit(ctx.prop);
        return locate(new MemberStep(prop, false), ctx);
    }

    @Override
    public ASTNode visitForTargetBracketStep(JSParser.ForTargetBracketStepContext ctx) {
        ASTNode index = visit(ctx.index);
        return locate(new MemberStep(index, true), ctx);
    }

    @Override
    public ASTNode visitWhileStatement(JSParser.WhileStatementContext ctx) {
        ASTNode test = visit(ctx.test);
        ASTNode body = visit(ctx.body);
        return locate(new WhileStatement(test, body), ctx);
    }

    @Override
    public ASTNode visitDoWhileStatement(JSParser.DoWhileStatementContext ctx) {
        ASTNode body = visit(ctx.body);
        ASTNode test = visit(ctx.test);
        return locate(new DoWhileStatement(body, test), ctx);
    }

    @Override
    public ASTNode visitWithStatement(JSParser.WithStatementContext ctx) {
        ASTNode obj = visit(ctx.obj);
        ASTNode body = visit(ctx.body);
        return locate(new WithStatement(obj, body), ctx);
    }

    @Override
    public ASTNode visitContinueStatement(JSParser.ContinueStatementContext ctx) {
        ASTNode label = ctx.label != null ? visit(ctx.label) : null;
        return locate(new ContinueStatement(label), ctx);
    }

    @Override
    public ASTNode visitBreakStatement(JSParser.BreakStatementContext ctx) {
        ASTNode label = ctx.label != null ? visit(ctx.label) : null;
        return locate(new BreakStatement(label), ctx);
    }

    @Override
    public ASTNode visitReturnStatement(JSParser.ReturnStatementContext ctx) {
        ASTNode arg = ctx.arg != null ? visit(ctx.arg) : null;
        return locate(new ReturnStatement(arg), ctx);
    }

    @Override
    public ASTNode visitThrowStatement(JSParser.ThrowStatementContext ctx) {
        ASTNode arg = visit(ctx.arg);
        return locate(new ThrowStatement(arg), ctx);
    }

    @Override
    public ASTNode visitTryCatchStatement(JSParser.TryCatchStatementContext ctx) {
        ASTNode block = visit(ctx.block);
        ASTNode handler = visit(ctx.handler);
        ASTNode finalizer = ctx.finalizer != null ? visit(ctx.finalizer) : null;
        return locate(new TryStatement(block, handler, finalizer), ctx);
    }

    @Override
    public ASTNode visitTryFinallyStatement(JSParser.TryFinallyStatementContext ctx) {
        ASTNode block = visit(ctx.block);
        ASTNode finalizer = visit(ctx.finalizer);
        return locate(new TryStatement(block, null, finalizer), ctx);
    }

    @Override
    public ASTNode visitCatchClause(JSParser.CatchClauseContext ctx) {
        ASTNode param = ctx.param != null ? visit(ctx.param) : null;
        ASTNode body = visit(ctx.body);
        return locate(new CatchClause(param, body), ctx);
    }

    @Override
    public ASTNode visitFinallyBlock(JSParser.FinallyBlockContext ctx) {
        return visit(ctx.body);
    }

    @Override
    public ASTNode visitDebuggerStatement(JSParser.DebuggerStatementContext ctx) {
        return locate(new DebuggerStatement(), ctx);
    }

    // ==================== Functions ====================

    @Override
    public ASTNode visitFunctionDeclaration(JSParser.FunctionDeclarationContext ctx) {
        ASTNode id = visit(ctx.id);
        List<ASTNode> params = visitNodeList(ctx.params);
        ASTNode body = visit(ctx.body);
        boolean isAsync = ctx.isAsync != null;
        boolean isGen = ctx.isGen != null;
        return locate(new FunctionDeclaration(id, params, body, isAsync, isGen), ctx);
    }

    @Override
    public ASTNode visitFunctionExpression(JSParser.FunctionExpressionContext ctx) {
        ASTNode id = ctx.id != null ? visit(ctx.id) : null;
        List<ASTNode> params = visitNodeList(ctx.params);
        ASTNode body = visit(ctx.body);
        boolean isAsync = ctx.isAsync != null;
        boolean isGen = ctx.isGen != null;
        return locate(new FunctionExpression(id, params, body, isAsync, isGen), ctx);
    }

    @Override
    public ASTNode visitArrowFunctionBlock(JSParser.ArrowFunctionBlockContext ctx) {
        List<ASTNode> params = visitNodeList(ctx.params);
        ASTNode body = visit(ctx.body);
        boolean isAsync = ctx.isAsync != null;
        return locate(new ArrowFunctionExpression(params, body, isAsync, false), ctx);
    }

    @Override
    public ASTNode visitArrowFunctionExprBody(JSParser.ArrowFunctionExprBodyContext ctx) {
        List<ASTNode> params = visitNodeList(ctx.params);
        ASTNode body = visit(ctx.body);
        boolean isAsync = ctx.isAsync != null;
        return locate(new ArrowFunctionExpression(params, body, isAsync, true), ctx);
    }

    @Override
    public ASTNode visitArrowParamIdent(JSParser.ArrowParamIdentContext ctx) {
        ASTNode param = visit(ctx.ident());
        return locate(new NodeList(List.of(param)), ctx);
    }

    @Override
    public ASTNode visitArrowParamList(JSParser.ArrowParamListContext ctx) {
        return visit(ctx.formalParameters());
    }

    @Override
    public ASTNode visitFormalParamsEmpty(JSParser.FormalParamsEmptyContext ctx) {
        return locate(new NodeList(Collections.emptyList()), ctx);
    }

    @Override
    public ASTNode visitFormalParamsRestOnly(JSParser.FormalParamsRestOnlyContext ctx) {
        ASTNode rest = visit(ctx.rest);
        return locate(new NodeList(List.of(rest)), ctx);
    }

    @Override
    public ASTNode visitFormalParamsList(JSParser.FormalParamsListContext ctx) {
        List<ASTNode> params = new ArrayList<>();
        for (JSParser.FormalParameterContext paramCtx : ctx.params) {
            params.add(visit(paramCtx));
        }
        if (ctx.rest != null) {
            params.add(visit(ctx.rest));
        }
        return locate(new NodeList(params), ctx);
    }

    @Override
    public ASTNode visitFormalParam(JSParser.FormalParamContext ctx) {
        ASTNode target = visit(ctx.target);
        if (ctx.defaultVal != null) {
            ASTNode defVal = visit(ctx.defaultVal);
            return locate(new AssignmentPattern(target, defVal), ctx);
        }
        return target;
    }

    @Override
    public ASTNode visitRestParam(JSParser.RestParamContext ctx) {
        ASTNode arg = visit(ctx.arg);
        return locate(new RestElement(arg), ctx);
    }

    @Override
    public ASTNode visitFunctionBlockBody(JSParser.FunctionBlockBodyContext ctx) {
        List<ASTNode> body = new ArrayList<>();
        for (JSParser.StatementContext stmtCtx : ctx.statement()) {
            body.add(visit(stmtCtx));
        }
        return locate(new BlockStatement(body), ctx);
    }

    // ==================== Classes ====================

    @Override
    public ASTNode visitClassDeclaration(JSParser.ClassDeclarationContext ctx) {
        ASTNode id = visit(ctx.id);
        ASTNode superClass = ctx.superClass != null ? visit(ctx.superClass) : null;
        ASTNode body = visit(ctx.body);
        return locate(new ClassDeclaration(id, superClass, body), ctx);
    }

    @Override
    public ASTNode visitClassExpression(JSParser.ClassExpressionContext ctx) {
        ASTNode id = ctx.id != null ? visit(ctx.id) : null;
        ASTNode superClass = ctx.superClass != null ? visit(ctx.superClass) : null;
        ASTNode body = visit(ctx.body);
        return locate(new ClassExpression(id, superClass, body), ctx);
    }

    @Override
    public ASTNode visitClassBody(JSParser.ClassBodyContext ctx) {
        List<ASTNode> elements = new ArrayList<>();
        for (JSParser.ClassElementContext elemCtx : ctx.classElement()) {
            ASTNode elem = visit(elemCtx);
            if (!(elem instanceof EmptyStatement)) {
                elements.add(elem);
            }
        }
        return locate(new ClassBody(elements), ctx);
    }

    @Override
    public ASTNode visitClassStaticBlock(JSParser.ClassStaticBlockContext ctx) {
        BlockStatement block = (BlockStatement) visit(ctx.blockStmt());
        return locate(new StaticBlock(block.getBody()), ctx);
    }

    @Override
    public ASTNode visitClassMethod(JSParser.ClassMethodContext ctx) {
        boolean isStatic = ctx.isStatic != null;
        boolean isAsync = ctx.isAsync != null;
        boolean isGen = ctx.isGen != null;
        boolean computed = isComputedClassElementName(ctx.key);
        ASTNode key = visit(ctx.key);
        List<ASTNode> params = visitNodeList(ctx.params);
        ASTNode body = visit(ctx.body);
        FunctionExpression fn = locate(new FunctionExpression(null, params, body, isAsync, isGen), ctx.params);

        String kind = "method";
        if (!isStatic && !isAsync && !isGen && !computed) {
            if (key instanceof Identifier id && "constructor".equals(id.getName())) {
                kind = "constructor";
            } else if (key instanceof Literal lit && "constructor".equals(lit.getValue())) {
                kind = "constructor";
            }
        }
        return locate(new MethodDefinition(key, fn, kind, computed, isStatic), ctx);
    }

    @Override
    public ASTNode visitClassGetter(JSParser.ClassGetterContext ctx) {
        boolean isStatic = ctx.isStatic != null;
        boolean computed = isComputedClassElementName(ctx.key);
        ASTNode key = visit(ctx.key);
        ASTNode body = visit(ctx.body);
        FunctionExpression fn = locate(new FunctionExpression(null, Collections.emptyList(), body, false, false), ctx.body);
        return locate(new MethodDefinition(key, fn, "get", computed, isStatic), ctx);
    }

    @Override
    public ASTNode visitClassSetter(JSParser.ClassSetterContext ctx) {
        boolean isStatic = ctx.isStatic != null;
        boolean computed = isComputedClassElementName(ctx.key);
        ASTNode key = visit(ctx.key);
        ASTNode param = visit(ctx.param);
        ASTNode body = visit(ctx.body);
        FunctionExpression fn = locate(new FunctionExpression(null, List.of(param), body, false, false), ctx.param);
        return locate(new MethodDefinition(key, fn, "set", computed, isStatic), ctx);
    }

    @Override
    public ASTNode visitClassField(JSParser.ClassFieldContext ctx) {
        boolean isStatic = ctx.isStatic != null;
        boolean computed = isComputedClassElementName(ctx.key);
        ASTNode key = visit(ctx.key);
        ASTNode value = ctx.init != null ? visit(ctx.init) : null;
        return locate(new PropertyDefinition(key, value, computed, isStatic), ctx);
    }

    @Override
    public ASTNode visitClassEmptyElement(JSParser.ClassEmptyElementContext ctx) {
        return locate(new EmptyStatement(), ctx);
    }

    @Override
    public ASTNode visitClassElemNameIdent(JSParser.ClassElemNameIdentContext ctx) {
        return visit(ctx.identifierName());
    }

    @Override
    public ASTNode visitClassElemNamePrivate(JSParser.ClassElemNamePrivateContext ctx) {
        return createPrivateIdentifier(ctx.PRIVATE_IDENTIFIER().getSymbol());
    }

    @Override
    public ASTNode visitClassElemNameString(JSParser.ClassElemNameStringContext ctx) {
        return createStringLiteral(ctx.STRING().getSymbol());
    }

    @Override
    public ASTNode visitClassElemNameNumber(JSParser.ClassElemNameNumberContext ctx) {
        return visit(ctx.numericLit());
    }

    @Override
    public ASTNode visitClassElemNameComputed(JSParser.ClassElemNameComputedContext ctx) {
        return visit(ctx.expressionSequence());
    }

    // ==================== Modules (Import / Export) ====================

    @Override
    public ASTNode visitImportSideEffect(JSParser.ImportSideEffectContext ctx) {
        ASTNode source = createStringLiteral(ctx.source);
        return locate(new ImportDeclaration(Collections.emptyList(), source), ctx);
    }

    @Override
    public ASTNode visitImportFrom(JSParser.ImportFromContext ctx) {
        List<ASTNode> specifiers = visitNodeList(ctx.clause);
        ASTNode source = createStringLiteral(ctx.source);
        return locate(new ImportDeclaration(specifiers, source), ctx);
    }

    @Override
    public ASTNode visitImportDefaultClause(JSParser.ImportDefaultClauseContext ctx) {
        List<ASTNode> specs = new ArrayList<>();
        ASTNode defLocal = visit(ctx.defId);
        specs.add(locate(new ImportDefaultSpecifier(defLocal), ctx.defId));
        if (ctx.ns != null) {
            specs.add(visit(ctx.ns));
        } else if (ctx.named != null) {
            specs.addAll(visitNodeList(ctx.named));
        }
        return locate(new NodeList(specs), ctx);
    }

    @Override
    public ASTNode visitImportNamespaceClause(JSParser.ImportNamespaceClauseContext ctx) {
        ASTNode nsSpec = visit(ctx.ns);
        return locate(new NodeList(List.of(nsSpec)), ctx);
    }

    @Override
    public ASTNode visitImportNamedClause(JSParser.ImportNamedClauseContext ctx) {
        return visit(ctx.named);
    }

    @Override
    public ASTNode visitImportNamespaceSpec(JSParser.ImportNamespaceSpecContext ctx) {
        ASTNode local = visit(ctx.local);
        return locate(new ImportNamespaceSpecifier(local), ctx);
    }

    @Override
    public ASTNode visitNamedImportsEmpty(JSParser.NamedImportsEmptyContext ctx) {
        return locate(new NodeList(Collections.emptyList()), ctx);
    }

    @Override
    public ASTNode visitNamedImportsList(JSParser.NamedImportsListContext ctx) {
        List<ASTNode> specs = new ArrayList<>();
        for (JSParser.ImportSpecContext specCtx : ctx.specs) {
            specs.add(visit(specCtx));
        }
        return locate(new NodeList(specs), ctx);
    }

    @Override
    public ASTNode visitImportSpecAlias(JSParser.ImportSpecAliasContext ctx) {
        ASTNode imported = visit(ctx.imported);
        ASTNode local = visit(ctx.local);
        return locate(new ImportSpecifier(imported, local), ctx);
    }

    @Override
    public ASTNode visitImportSpecLocal(JSParser.ImportSpecLocalContext ctx) {
        ASTNode imported = visit(ctx.local);
        ASTNode local = visit(ctx.local);
        return locate(new ImportSpecifier(imported, local), ctx);
    }

    @Override
    public ASTNode visitExportAll(JSParser.ExportAllContext ctx) {
        ASTNode exported = ctx.exported != null ? visit(ctx.exported) : null;
        ASTNode source = createStringLiteral(ctx.source);
        return locate(new ExportAllDeclaration(exported, source), ctx);
    }

    @Override
    public ASTNode visitExportNamed(JSParser.ExportNamedContext ctx) {
        List<ASTNode> specifiers = visitNodeList(ctx.named);
        ASTNode source = ctx.source != null ? createStringLiteral(ctx.source) : null;
        return locate(new ExportNamedDeclaration(null, specifiers, source), ctx);
    }

    @Override
    public ASTNode visitExportVariable(JSParser.ExportVariableContext ctx) {
        ASTNode decl = visit(ctx.varStmt());
        return locate(new ExportNamedDeclaration(decl, Collections.emptyList(), null), ctx);
    }

    @Override
    public ASTNode visitExportFunction(JSParser.ExportFunctionContext ctx) {
        ASTNode decl = visit(ctx.funcDecl());
        return locate(new ExportNamedDeclaration(decl, Collections.emptyList(), null), ctx);
    }

    @Override
    public ASTNode visitExportClass(JSParser.ExportClassContext ctx) {
        ASTNode decl = visit(ctx.classDecl());
        return locate(new ExportNamedDeclaration(decl, Collections.emptyList(), null), ctx);
    }

    @Override
    public ASTNode visitExportDefaultFunction(JSParser.ExportDefaultFunctionContext ctx) {
        ASTNode id = ctx.id != null ? visit(ctx.id) : null;
        List<ASTNode> params = visitNodeList(ctx.params);
        ASTNode body = visit(ctx.body);
        boolean isAsync = ctx.isAsync != null;
        boolean isGen = ctx.isGen != null;
        ASTNode fnDecl = locate(new FunctionDeclaration(id, params, body, isAsync, isGen), ctx);
        return locate(new ExportDefaultDeclaration(fnDecl), ctx);
    }

    @Override
    public ASTNode visitExportDefaultClass(JSParser.ExportDefaultClassContext ctx) {
        ASTNode id = ctx.id != null ? visit(ctx.id) : null;
        ASTNode superClass = ctx.superClass != null ? visit(ctx.superClass) : null;
        ASTNode body = visit(ctx.body);
        ASTNode classDecl = locate(new ClassDeclaration(id, superClass, body), ctx);
        return locate(new ExportDefaultDeclaration(classDecl), ctx);
    }

    @Override
    public ASTNode visitExportDefaultExpr(JSParser.ExportDefaultExprContext ctx) {
        ASTNode expr = visit(ctx.expr);
        return locate(new ExportDefaultDeclaration(expr), ctx);
    }

    @Override
    public ASTNode visitNamedExportsEmpty(JSParser.NamedExportsEmptyContext ctx) {
        return locate(new NodeList(Collections.emptyList()), ctx);
    }

    @Override
    public ASTNode visitNamedExportsList(JSParser.NamedExportsListContext ctx) {
        List<ASTNode> specs = new ArrayList<>();
        for (JSParser.ExportSpecContext specCtx : ctx.specs) {
            specs.add(visit(specCtx));
        }
        return locate(new NodeList(specs), ctx);
    }

    @Override
    public ASTNode visitExportSpecifier(JSParser.ExportSpecifierContext ctx) {
        ASTNode local = visit(ctx.local);
        ASTNode exported = ctx.exported != null ? visit(ctx.exported) : visit(ctx.local);
        return locate(new ExportSpecifier(local, exported), ctx);
    }

    @Override
    public ASTNode visitModuleExportIdent(JSParser.ModuleExportIdentContext ctx) {
        return visit(ctx.identifierName());
    }

    @Override
    public ASTNode visitModuleExportString(JSParser.ModuleExportStringContext ctx) {
        return createStringLiteral(ctx.STRING().getSymbol());
    }

    // ==================== Expressions (12 Precedence Levels) ====================

    @Override
    public ASTNode visitExprSequence(JSParser.ExprSequenceContext ctx) {
        List<JSParser.ExpressionContext> exprContexts = ctx.expression();
        if (exprContexts.size() == 1) {
            return visit(exprContexts.get(0));
        }
        List<ASTNode> expressions = new ArrayList<>();
        for (JSParser.ExpressionContext exprCtx : exprContexts) {
            expressions.add(visit(exprCtx));
        }
        return locate(new SequenceExpression(expressions), ctx);
    }

    @Override
    public ASTNode visitDotMemberExpression(JSParser.DotMemberExpressionContext ctx) {
        ASTNode object = visit(ctx.expression());
        ASTNode property = visit(ctx.prop);
        return locate(new MemberExpression(object, property, false, false), ctx);
    }

    @Override
    public ASTNode visitOptionalDotMemberExpression(JSParser.OptionalDotMemberExpressionContext ctx) {
        ASTNode object = visit(ctx.expression());
        ASTNode property = visit(ctx.prop);
        return locate(new MemberExpression(object, property, false, true), ctx);
    }

    @Override
    public ASTNode visitComputedMemberExpression(JSParser.ComputedMemberExpressionContext ctx) {
        ASTNode object = visit(ctx.expression());
        ASTNode property = visit(ctx.index);
        boolean optional = ctx.opt != null;
        return locate(new MemberExpression(object, property, true, optional), ctx);
    }

    @Override
    public ASTNode visitCallExpression(JSParser.CallExpressionContext ctx) {
        ASTNode callee = visit(ctx.expression());
        List<ASTNode> args = visitNodeList(ctx.args);
        boolean optional = ctx.opt != null;
        return locate(new CallExpression(callee, args, optional), ctx);
    }

    @Override
    public ASTNode visitTaggedTemplateExpression(JSParser.TaggedTemplateExpressionContext ctx) {
        ASTNode tag = visit(ctx.expression());
        ASTNode quasi = visit(ctx.quasi);
        return locate(new TaggedTemplateExpression(tag, quasi), ctx);
    }

    @Override
    public ASTNode visitPrimaryExpr(JSParser.PrimaryExprContext ctx) {
        return visit(ctx.primaryExpression());
    }

    @Override
    public ASTNode visitPostfixUpdateExpression(JSParser.PostfixUpdateExpressionContext ctx) {
        ASTNode arg = visit(ctx.expression());
        return locate(new UpdateExpression(ctx.op.getText(), arg, false), ctx);
    }

    @Override
    public ASTNode visitUnaryExpression(JSParser.UnaryExpressionContext ctx) {
        ASTNode arg = visit(ctx.expression());
        return locate(new UnaryExpression(ctx.op.getText(), arg, true), ctx);
    }

    @Override
    public ASTNode visitPrefixUpdateExpression(JSParser.PrefixUpdateExpressionContext ctx) {
        ASTNode arg = visit(ctx.expression());
        return locate(new UpdateExpression(ctx.op.getText(), arg, true), ctx);
    }

    @Override
    public ASTNode visitAwaitExpression(JSParser.AwaitExpressionContext ctx) {
        ASTNode arg = visit(ctx.expression());
        return locate(new AwaitExpression(arg), ctx);
    }

    @Override
    public ASTNode visitYieldExpression(JSParser.YieldExpressionContext ctx) {
        ASTNode arg = visit(ctx.expression());
        boolean delegate = ctx.delegate != null;
        return locate(new YieldExpression(arg, delegate), ctx);
    }

    @Override
    public ASTNode visitExponentiationExpression(JSParser.ExponentiationExpressionContext ctx) {
        ASTNode left = visit(ctx.expression(0));
        ASTNode right = visit(ctx.expression(1));
        return locate(new BinaryExpression(ctx.op.getText(), left, right), ctx);
    }

    @Override
    public ASTNode visitMultiplicativeExpression(JSParser.MultiplicativeExpressionContext ctx) {
        ASTNode left = visit(ctx.expression(0));
        ASTNode right = visit(ctx.expression(1));
        return locate(new BinaryExpression(ctx.op.getText(), left, right), ctx);
    }

    @Override
    public ASTNode visitAdditiveExpression(JSParser.AdditiveExpressionContext ctx) {
        ASTNode left = visit(ctx.expression(0));
        ASTNode right = visit(ctx.expression(1));
        return locate(new BinaryExpression(ctx.op.getText(), left, right), ctx);
    }

    @Override
    public ASTNode visitShiftExpression(JSParser.ShiftExpressionContext ctx) {
        ASTNode left = visit(ctx.expression(0));
        ASTNode right = visit(ctx.expression(1));
        return locate(new BinaryExpression(ctx.op.getText(), left, right), ctx);
    }

    @Override
    public ASTNode visitRelationalExpression(JSParser.RelationalExpressionContext ctx) {
        ASTNode left = visit(ctx.expression(0));
        ASTNode right = visit(ctx.expression(1));
        return locate(new BinaryExpression(ctx.op.getText(), left, right), ctx);
    }

    @Override
    public ASTNode visitEqualityExpression(JSParser.EqualityExpressionContext ctx) {
        ASTNode left = visit(ctx.expression(0));
        ASTNode right = visit(ctx.expression(1));
        return locate(new BinaryExpression(ctx.op.getText(), left, right), ctx);
    }

    @Override
    public ASTNode visitBitwiseAndExpression(JSParser.BitwiseAndExpressionContext ctx) {
        ASTNode left = visit(ctx.expression(0));
        ASTNode right = visit(ctx.expression(1));
        return locate(new BinaryExpression(ctx.op.getText(), left, right), ctx);
    }

    @Override
    public ASTNode visitBitwiseXorExpression(JSParser.BitwiseXorExpressionContext ctx) {
        ASTNode left = visit(ctx.expression(0));
        ASTNode right = visit(ctx.expression(1));
        return locate(new BinaryExpression(ctx.op.getText(), left, right), ctx);
    }

    @Override
    public ASTNode visitBitwiseOrExpression(JSParser.BitwiseOrExpressionContext ctx) {
        ASTNode left = visit(ctx.expression(0));
        ASTNode right = visit(ctx.expression(1));
        return locate(new BinaryExpression(ctx.op.getText(), left, right), ctx);
    }

    @Override
    public ASTNode visitLogicalAndExpression(JSParser.LogicalAndExpressionContext ctx) {
        ASTNode left = visit(ctx.expression(0));
        ASTNode right = visit(ctx.expression(1));
        return locate(new LogicalExpression(ctx.op.getText(), left, right), ctx);
    }

    @Override
    public ASTNode visitLogicalOrNullishExpression(JSParser.LogicalOrNullishExpressionContext ctx) {
        ASTNode left = visit(ctx.expression(0));
        ASTNode right = visit(ctx.expression(1));
        return locate(new LogicalExpression(ctx.op.getText(), left, right), ctx);
    }

    @Override
    public ASTNode visitConditionalExpression(JSParser.ConditionalExpressionContext ctx) {
        ASTNode test = visit(ctx.expression(0));
        ASTNode consequent = visit(ctx.expression(1));
        ASTNode alternate = visit(ctx.expression(2));
        return locate(new ConditionalExpression(test, consequent, alternate), ctx);
    }

    @Override
    public ASTNode visitAssignmentExpression(JSParser.AssignmentExpressionContext ctx) {
        ASTNode left = visit(ctx.expression(0));
        String operator = visitTokenValue(ctx.op);
        ASTNode right = visit(ctx.expression(1));
        return locate(new AssignmentExpression(operator, left, right), ctx);
    }

    @Override
    public ASTNode visitMemberPropIdent(JSParser.MemberPropIdentContext ctx) {
        return visit(ctx.identifierName());
    }

    @Override
    public ASTNode visitMemberPropPrivate(JSParser.MemberPropPrivateContext ctx) {
        return createPrivateIdentifier(ctx.PRIVATE_IDENTIFIER().getSymbol());
    }

    @Override
    public ASTNode visitAssignOp(JSParser.AssignOpContext ctx) {
        return locate(new TokenValue(ctx.op.getText()), ctx);
    }

    // ==================== Primary, New, Calls, Arrays, Objects, Templates ====================

    @Override
    public ASTNode visitArrowFunctionExpr(JSParser.ArrowFunctionExprContext ctx) {
        return visit(ctx.arrowFunc());
    }

    @Override
    public ASTNode visitNewTargetExpr(JSParser.NewTargetExprContext ctx) {
        ASTNode meta = locate(new Identifier("new"), ctx.NEW().getSymbol());
        ASTNode prop = visit(ctx.prop);
        return locate(new MetaProperty(meta, prop), ctx);
    }

    @Override
    public ASTNode visitPrimaryNewExpr(JSParser.PrimaryNewExprContext ctx) {
        return visit(ctx.newExpr());
    }

    @Override
    public ASTNode visitBasePrimaryExpr(JSParser.BasePrimaryExprContext ctx) {
        return visit(ctx.basePrimary());
    }

    @Override
    public ASTNode visitBareYieldExpr(JSParser.BareYieldExprContext ctx) {
        return locate(new YieldExpression(null, false), ctx);
    }

    @Override
    public ASTNode visitBaseFunctionExpr(JSParser.BaseFunctionExprContext ctx) {
        return visit(ctx.funcExpr());
    }

    @Override
    public ASTNode visitBaseClassExpr(JSParser.BaseClassExprContext ctx) {
        return visit(ctx.classExpr());
    }

    @Override
    public ASTNode visitImportMetaExpr(JSParser.ImportMetaExprContext ctx) {
        ASTNode meta = locate(new Identifier("import"), ctx.IMPORT().getSymbol());
        ASTNode prop = visit(ctx.prop);
        return locate(new MetaProperty(meta, prop), ctx);
    }

    @Override
    public ASTNode visitDynamicImportExpr(JSParser.DynamicImportExprContext ctx) {
        ASTNode source = visit(ctx.src);
        ASTNode options = ctx.opts != null ? visit(ctx.opts) : null;
        return locate(new ImportExpression(source, options), ctx);
    }

    @Override
    public ASTNode visitParenExpr(JSParser.ParenExprContext ctx) {
        return visit(ctx.expressionSequence());
    }

    @Override
    public ASTNode visitThisExpression(JSParser.ThisExpressionContext ctx) {
        return locate(new ThisExpression(), ctx);
    }

    @Override
    public ASTNode visitSuperExpression(JSParser.SuperExpressionContext ctx) {
        return locate(new Super(), ctx);
    }

    @Override
    public ASTNode visitBaseIdentifier(JSParser.BaseIdentifierContext ctx) {
        return visit(ctx.ident());
    }

    @Override
    public ASTNode visitBaseLiteral(JSParser.BaseLiteralContext ctx) {
        return visit(ctx.lit());
    }

    @Override
    public ASTNode visitBaseArrayLiteral(JSParser.BaseArrayLiteralContext ctx) {
        return visit(ctx.arrayLit());
    }

    @Override
    public ASTNode visitBaseObjectLiteral(JSParser.BaseObjectLiteralContext ctx) {
        return visit(ctx.objectLit());
    }

    @Override
    public ASTNode visitBaseTemplateLiteral(JSParser.BaseTemplateLiteralContext ctx) {
        return visit(ctx.templateLit());
    }

    @Override
    public ASTNode visitNewExpression(JSParser.NewExpressionContext ctx) {
        ASTNode callee = visit(ctx.callee);
        List<ASTNode> args = ctx.args != null ? visitNodeList(ctx.args) : Collections.emptyList();
        return locate(new NewExpression(callee, args), ctx);
    }

    @Override
    public ASTNode visitNewCalleeDotMember(JSParser.NewCalleeDotMemberContext ctx) {
        ASTNode object = visit(ctx.newCallee());
        ASTNode property = visit(ctx.prop);
        return locate(new MemberExpression(object, property, false, false), ctx);
    }

    @Override
    public ASTNode visitNewCalleeComputedMember(JSParser.NewCalleeComputedMemberContext ctx) {
        ASTNode object = visit(ctx.newCallee());
        ASTNode property = visit(ctx.index);
        return locate(new MemberExpression(object, property, true, false), ctx);
    }

    @Override
    public ASTNode visitNewCalleeNewTarget(JSParser.NewCalleeNewTargetContext ctx) {
        ASTNode meta = locate(new Identifier("new"), ctx.NEW().getSymbol());
        ASTNode prop = visit(ctx.prop);
        return locate(new MetaProperty(meta, prop), ctx);
    }

    @Override
    public ASTNode visitNewCalleeNestedNew(JSParser.NewCalleeNestedNewContext ctx) {
        ASTNode callee = visit(ctx.callee);
        List<ASTNode> args = ctx.args != null ? visitNodeList(ctx.args) : Collections.emptyList();
        return locate(new NewExpression(callee, args), ctx);
    }

    @Override
    public ASTNode visitNewCalleeBase(JSParser.NewCalleeBaseContext ctx) {
        return visit(ctx.basePrimary());
    }

    @Override
    public ASTNode visitArgsEmpty(JSParser.ArgsEmptyContext ctx) {
        return locate(new NodeList(Collections.emptyList()), ctx);
    }

    @Override
    public ASTNode visitArgsList(JSParser.ArgsListContext ctx) {
        List<ASTNode> args = new ArrayList<>();
        for (JSParser.ArgumentContext argCtx : ctx.args) {
            args.add(visit(argCtx));
        }
        return locate(new NodeList(args), ctx);
    }

    @Override
    public ASTNode visitSpreadArg(JSParser.SpreadArgContext ctx) {
        ASTNode arg = visit(ctx.expression());
        return locate(new SpreadElement(arg), ctx);
    }

    @Override
    public ASTNode visitExprArg(JSParser.ExprArgContext ctx) {
        return visit(ctx.expression());
    }

    @Override
    public ASTNode visitArrayExpression(JSParser.ArrayExpressionContext ctx) {
        List<ASTNode> elements = new ArrayList<>();
        for (JSParser.ArrayItemContext itemCtx : ctx.items) {
            elements.add(visit(itemCtx));
        }
        if (ctx.lastElem != null) {
            elements.add(visit(ctx.lastElem));
        }
        return locate(new ArrayExpression(elements), ctx);
    }

    @Override
    public ASTNode visitArrayItemElement(JSParser.ArrayItemElementContext ctx) {
        return visit(ctx.elem);
    }

    @Override
    public ASTNode visitArrayItemHole(JSParser.ArrayItemHoleContext ctx) {
        return null;
    }

    @Override
    public ASTNode visitSpreadArrayElem(JSParser.SpreadArrayElemContext ctx) {
        ASTNode arg = visit(ctx.expression());
        return locate(new SpreadElement(arg), ctx);
    }

    @Override
    public ASTNode visitExprArrayElem(JSParser.ExprArrayElemContext ctx) {
        return visit(ctx.expression());
    }

    @Override
    public ASTNode visitObjectEmpty(JSParser.ObjectEmptyContext ctx) {
        return locate(new ObjectExpression(Collections.emptyList()), ctx);
    }

    @Override
    public ASTNode visitObjectProps(JSParser.ObjectPropsContext ctx) {
        List<ASTNode> props = new ArrayList<>();
        for (JSParser.PropertyAssignmentContext propCtx : ctx.props) {
            props.add(visit(propCtx));
        }
        return locate(new ObjectExpression(props), ctx);
    }

    @Override
    public ASTNode visitSpreadProperty(JSParser.SpreadPropertyContext ctx) {
        ASTNode arg = visit(ctx.expression());
        return locate(new SpreadElement(arg), ctx);
    }

    @Override
    public ASTNode visitKeyValueProperty(JSParser.KeyValuePropertyContext ctx) {
        ASTNode key = visit(ctx.key);
        ASTNode value = visit(ctx.val);
        boolean computed = isComputedPropertyName(ctx.key);
        return locate(new Property(key, value, "init", false, false, computed), ctx);
    }

    @Override
    public ASTNode visitMethodProperty(JSParser.MethodPropertyContext ctx) {
        boolean isAsync = ctx.isAsync != null;
        boolean isGen = ctx.isGen != null;
        boolean computed = isComputedPropertyName(ctx.key);
        ASTNode key = visit(ctx.key);
        List<ASTNode> params = visitNodeList(ctx.params);
        ASTNode body = visit(ctx.body);
        FunctionExpression fn = locate(new FunctionExpression(null, params, body, isAsync, isGen), ctx.params);
        return locate(new Property(key, fn, "init", true, false, computed), ctx);
    }

    @Override
    public ASTNode visitGetterProperty(JSParser.GetterPropertyContext ctx) {
        boolean computed = isComputedPropertyName(ctx.key);
        ASTNode key = visit(ctx.key);
        ASTNode body = visit(ctx.body);
        FunctionExpression fn = locate(new FunctionExpression(null, Collections.emptyList(), body, false, false), ctx.body);
        return locate(new Property(key, fn, "get", false, false, computed), ctx);
    }

    @Override
    public ASTNode visitSetterProperty(JSParser.SetterPropertyContext ctx) {
        boolean computed = isComputedPropertyName(ctx.key);
        ASTNode key = visit(ctx.key);
        ASTNode param = visit(ctx.param);
        ASTNode body = visit(ctx.body);
        FunctionExpression fn = locate(new FunctionExpression(null, List.of(param), body, false, false), ctx.param);
        return locate(new Property(key, fn, "set", false, false, computed), ctx);
    }

    @Override
    public ASTNode visitShorthandProperty(JSParser.ShorthandPropertyContext ctx) {
        ASTNode key = visit(ctx.id);
        ASTNode value;
        if (ctx.defaultVal != null) {
            ASTNode target = visit(ctx.id);
            ASTNode defVal = visit(ctx.defaultVal);
            value = locate(new AssignmentPattern(target, defVal), ctx);
        } else {
            value = visit(ctx.id);
        }
        return locate(new Property(key, value, "init", false, true, false), ctx);
    }

    @Override
    public ASTNode visitPropNameIdent(JSParser.PropNameIdentContext ctx) {
        return visit(ctx.identifierName());
    }

    @Override
    public ASTNode visitPropNameString(JSParser.PropNameStringContext ctx) {
        return createStringLiteral(ctx.STRING().getSymbol());
    }

    @Override
    public ASTNode visitPropNameNumber(JSParser.PropNameNumberContext ctx) {
        return visit(ctx.numericLit());
    }

    @Override
    public ASTNode visitPropNameComputed(JSParser.PropNameComputedContext ctx) {
        return visit(ctx.expressionSequence());
    }

    @Override
    public ASTNode visitTemplateLiteral(JSParser.TemplateLiteralContext ctx) {
        List<ASTNode> quasis = new ArrayList<>();
        List<ASTNode> expressions = new ArrayList<>();
        StringBuilder pendingRaw = new StringBuilder();
        StringBuilder pendingCooked = new StringBuilder();
        ParserRuleContext pendingCtx = ctx;

        for (JSParser.TemplatePartContext partCtx : ctx.parts) {
            ASTNode part = visit(partCtx);
            if (part instanceof TemplateElement elem) {
                if (pendingRaw.isEmpty()) {
                    pendingCtx = partCtx;
                }
                pendingRaw.append(elem.getRaw());
                pendingCooked.append(elem.getCooked());
            } else {
                quasis.add(locate(new TemplateElement(pendingRaw.toString(), pendingCooked.toString(), false), pendingCtx));
                pendingRaw.setLength(0);
                pendingCooked.setLength(0);
                pendingCtx = partCtx;
                expressions.add(part);
            }
        }
        quasis.add(locate(new TemplateElement(pendingRaw.toString(), pendingCooked.toString(), true), pendingCtx));
        return locate(new TemplateLiteral(quasis, expressions), ctx);
    }

    @Override
    public ASTNode visitTemplateTextPart(JSParser.TemplateTextPartContext ctx) {
        String raw = ctx.text.getText();
        String cooked = unescapeContent(raw);
        return locate(new TemplateElement(raw, cooked, false), ctx);
    }

    @Override
    public ASTNode visitTemplateExprPart(JSParser.TemplateExprPartContext ctx) {
        return visit(ctx.expr);
    }

    // ==================== Literals & Identifiers ====================

    @Override
    public ASTNode visitTrueLiteral(JSParser.TrueLiteralContext ctx) {
        return locate(new Literal(Boolean.TRUE, ctx.TRUE().getText()), ctx);
    }

    @Override
    public ASTNode visitFalseLiteral(JSParser.FalseLiteralContext ctx) {
        return locate(new Literal(Boolean.FALSE, ctx.FALSE().getText()), ctx);
    }

    @Override
    public ASTNode visitNullLiteral(JSParser.NullLiteralContext ctx) {
        return locate(new Literal(null, ctx.NULL().getText()), ctx);
    }

    @Override
    public ASTNode visitUndefinedLiteral(JSParser.UndefinedLiteralContext ctx) {
        return locate(new Literal("undefined", ctx.UNDEFINED().getText()), ctx);
    }

    @Override
    public ASTNode visitStringLiteral(JSParser.StringLiteralContext ctx) {
        return createStringLiteral(ctx.STRING().getSymbol());
    }

    @Override
    public ASTNode visitNumericLitValue(JSParser.NumericLitValueContext ctx) {
        return visit(ctx.numericLit());
    }

    @Override
    public ASTNode visitIntegerLiteral(JSParser.IntegerLiteralContext ctx) {
        String raw = ctx.INTEGER().getText();
        return locate(new Literal(parseIntegerValue(raw, 10), raw), ctx);
    }

    @Override
    public ASTNode visitFloatLiteral(JSParser.FloatLiteralContext ctx) {
        String raw = ctx.FLOAT().getText();
        return locate(new Literal(parseFloatValue(raw), raw), ctx);
    }

    @Override
    public ASTNode visitHexLiteral(JSParser.HexLiteralContext ctx) {
        String raw = ctx.HEX_NUMBER().getText();
        return locate(new Literal(parseIntegerValue(raw, 16), raw), ctx);
    }

    @Override
    public ASTNode visitOctalLiteral(JSParser.OctalLiteralContext ctx) {
        String raw = ctx.OCTAL_NUMBER().getText();
        return locate(new Literal(parseIntegerValue(raw, 8), raw), ctx);
    }

    @Override
    public ASTNode visitBinaryLiteral(JSParser.BinaryLiteralContext ctx) {
        String raw = ctx.BINARY_NUMBER().getText();
        return locate(new Literal(parseIntegerValue(raw, 2), raw), ctx);
    }

    @Override
    public ASTNode visitBigIntLiteral(JSParser.BigIntLiteralContext ctx) {
        String raw = ctx.BIGINT().getText();
        return locate(new Literal(parseBigIntValue(raw), raw), ctx);
    }

    @Override
    public ASTNode visitIdentifier(JSParser.IdentifierContext ctx) {
        return locate(new Identifier(ctx.name.getText()), ctx);
    }

    @Override
    public ASTNode visitIdentifierNameNode(JSParser.IdentifierNameNodeContext ctx) {
        return locate(new Identifier(ctx.name.getText()), ctx);
    }
}
