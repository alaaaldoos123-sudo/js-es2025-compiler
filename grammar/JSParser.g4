parser grammar JSParser;

options { tokenVocab = JSLexer; }


prog
    : statement* EOF                                                                      #Program
    ;

statement
    : blockStmt                                                                           #StmtBlock
    | varStmt                                                                             #StmtVariable
    | emptyStmt                                                                           #StmtEmpty
    | ifStmt                                                                              #StmtIf
    | switchStmt                                                                          #StmtSwitch
    | forStmt                                                                             #StmtFor
    | whileStmt                                                                           #StmtWhile
    | doWhileStmt                                                                         #StmtDoWhile
    | withStmt                                                                            #StmtWith
    | continueStmt                                                                        #StmtContinue
    | breakStmt                                                                           #StmtBreak
    | returnStmt                                                                          #StmtReturn
    | throwStmt                                                                           #StmtThrow
    | tryStmt                                                                             #StmtTry
    | debuggerStmt                                                                        #StmtDebugger
    | funcDecl                                                                            #StmtFunction
    | classDecl                                                                           #StmtClass
    | importDecl                                                                          #StmtImport
    | exportDecl                                                                          #StmtExport
    | labeledStmt                                                                         #StmtLabeled
    | exprStmt                                                                            #StmtExpression
    ;

blockStmt
    : LBRACE statement* RBRACE                                                            #BlockStatement
    ;

emptyStmt
    : SEMI                                                                                #EmptyStatement
    ;

exprStmt
    : expressionSequence SEMI                                                             #ExpressionStatement
    ;

labeledStmt
    : label=ident COLON body=statement                                                    #LabeledStatement
    ;


varStmt
    : varDecl SEMI                                                                        #VarStatement
    ;

varDecl
    : varModifier varDeclaratorList                                                       #VariableDeclaration
    ;

varModifier
    : kind=(VAR | LET | CONST)                                                            #VariableModifier
    ;

varDeclaratorList
    : varDeclarator (COMMA varDeclarator)*                                                #VariableDeclaratorList
    ;

varDeclarator
    : id=bindingPattern (ASSIGN init=expression)?                                         #VariableDeclarator
    ;

bindingPattern
    : ident                                                                               #BindingIdent
    | arrayBindingPat                                                                     #BindingArray
    | objectBindingPat                                                                    #BindingObject
    ;

arrayBindingPat
    : LBRACK items+=arrayBindingItem* tail=arrayBindingTail? RBRACK                       #ArrayPattern
    ;

arrayBindingItem
    : elem=bindingElement COMMA                                                           #ArrayBindingElem
    | COMMA                                                                               #ArrayBindingHole
    ;

arrayBindingTail
    : bindingElement                                                                      #ArrayBindingTailElem
    | restBindingElem                                                                     #ArrayBindingTailRest
    ;

objectBindingPat
    : LBRACE RBRACE                                                                       #ObjectPatternEmpty
    | LBRACE props+=bindingProperty (COMMA props+=bindingProperty)* COMMA? RBRACE         #ObjectPatternProps
    | LBRACE (props+=bindingProperty COMMA)* rest=restBindingElem RBRACE                  #ObjectPatternRest
    ;

bindingProperty
    : key=propertyName COLON val=bindingElement                                           #BindingPropKeyValue
    | id=ident (ASSIGN defaultVal=expression)?                                            #BindingPropShorthand
    ;

bindingElement
    : target=bindingPattern (ASSIGN defaultVal=expression)?                               #BindingElem
    ;

restBindingElem
    : SPREAD arg=bindingPattern                                                           #RestElement
    ;

ifStmt
    : IF LPAREN test=expressionSequence RPAREN consequent=statement (ELSE alternate=statement)? #IfStatement
    ;

switchStmt
    : SWITCH LPAREN disc=expressionSequence RPAREN
      LBRACE before+=caseClause* def=defaultClause? after+=caseClause* RBRACE             #SwitchStatement
    ;

caseClause
    : CASE test=expressionSequence COLON consequent+=statement*                           #SwitchCaseClause
    ;

defaultClause
    : DEFAULT COLON consequent+=statement*                                                #SwitchDefaultClause
    ;

forStmt
    : FOR AWAIT LPAREN left=forInOfTarget OF right=expressionSequence RPAREN body=statement                 #ForAwaitOfStatement
    | FOR LPAREN left=forInOfTarget IN right=expressionSequence RPAREN body=statement                       #ForInStatement
    | FOR LPAREN left=forInOfTarget OF right=expressionSequence RPAREN body=statement                       #ForOfStatement
    | FOR LPAREN init=varDecl? SEMI test=expressionSequence? SEMI update=expressionSequence? RPAREN body=statement #ForVarStatement
    | FOR LPAREN init=expressionSequence SEMI test=expressionSequence? SEMI update=expressionSequence? RPAREN body=statement #ForExprStatement
    ;

forInOfTarget
    : varModifier bindingPattern                                                          #ForTargetVarDecl
    | bindingPattern                                                                      #ForTargetPattern
    | base=forTargetBase steps+=forTargetStep+                                            #ForTargetMember
    | LPAREN expressionSequence RPAREN                                                    #ForTargetParen
    ;

forTargetBase
    : ident                                                                               #ForTargetBaseIdent
    | THIS                                                                                #ForTargetBaseThis
    | LPAREN expressionSequence RPAREN                                                    #ForTargetBaseParen
    ;

forTargetStep
    : DOT prop=memberProperty                                                             #ForTargetDotStep
    | LBRACK index=expressionSequence RBRACK                                              #ForTargetBracketStep
    ;

whileStmt
    : WHILE LPAREN test=expressionSequence RPAREN body=statement                          #WhileStatement
    ;

doWhileStmt
    : DO body=statement WHILE LPAREN test=expressionSequence RPAREN SEMI                  #DoWhileStatement
    ;

withStmt
    : WITH LPAREN obj=expressionSequence RPAREN body=statement                            #WithStatement
    ;

continueStmt
    : CONTINUE label=ident? SEMI                                                          #ContinueStatement
    ;

breakStmt
    : BREAK label=ident? SEMI                                                             #BreakStatement
    ;

returnStmt
    : RETURN arg=expressionSequence? SEMI                                                 #ReturnStatement
    ;

throwStmt
    : THROW arg=expressionSequence SEMI                                                   #ThrowStatement
    ;

tryStmt
    : TRY block=blockStmt handler=catchClauseRule finalizer=finallyClause?                #TryCatchStatement
    | TRY block=blockStmt finalizer=finallyClause                                         #TryFinallyStatement
    ;

catchClauseRule
    : CATCH (LPAREN param=bindingPattern RPAREN)? body=blockStmt                          #CatchClause
    ;

finallyClause
    : FINALLY body=blockStmt                                                              #FinallyBlock
    ;

debuggerStmt
    : DEBUGGER SEMI                                                                       #DebuggerStatement
    ;

funcDecl
    : isAsync=ASYNC? FUNCTION isGen=STAR? id=ident params=formalParameters body=functionBody #FunctionDeclaration
    ;

funcExpr
    : isAsync=ASYNC? FUNCTION isGen=STAR? id=ident? params=formalParameters body=functionBody #FunctionExpression
    ;

arrowFunc
    : isAsync=ASYNC? params=arrowParameters ARROW body=functionBody                       #ArrowFunctionBlock
    | isAsync=ASYNC? params=arrowParameters ARROW body=expression                         #ArrowFunctionExprBody
    ;

arrowParameters
    : ident                                                                               #ArrowParamIdent
    | formalParameters                                                                    #ArrowParamList
    ;

formalParameters
    : LPAREN RPAREN                                                                       #FormalParamsEmpty
    | LPAREN rest=restParameter RPAREN                                                    #FormalParamsRestOnly
    | LPAREN params+=formalParameter (COMMA params+=formalParameter)* (COMMA rest=restParameter | COMMA?) RPAREN #FormalParamsList
    ;

formalParameter
    : target=bindingPattern (ASSIGN defaultVal=expression)?                               #FormalParam
    ;

restParameter
    : SPREAD arg=bindingPattern                                                           #RestParam
    ;

functionBody
    : LBRACE statement* RBRACE                                                            #FunctionBlockBody
    ;


classDecl
    : CLASS id=ident (EXTENDS superClass=expression)? body=classBodyRule                  #ClassDeclaration
    ;

classExpr
    : CLASS id=ident? (EXTENDS superClass=expression)? body=classBodyRule                 #ClassExpression
    ;

classBodyRule
    : LBRACE classElement* RBRACE                                                         #ClassBody
    ;

classElement
    : STATIC blockStmt                                                                    #ClassStaticBlock
    | isStatic=STATIC? isAsync=ASYNC? isGen=STAR? key=classElementName params=formalParameters body=functionBody #ClassMethod
    | isStatic=STATIC? GET key=classElementName LPAREN RPAREN body=functionBody           #ClassGetter
    | isStatic=STATIC? SET key=classElementName LPAREN param=formalParameter RPAREN body=functionBody #ClassSetter
    | isStatic=STATIC? key=classElementName (ASSIGN init=expression)? SEMI                #ClassField
    | SEMI                                                                                #ClassEmptyElement
    ;

classElementName
    : identifierName                                                                      #ClassElemNameIdent
    | PRIVATE_IDENTIFIER                                                                  #ClassElemNamePrivate
    | STRING                                                                              #ClassElemNameString
    | numericLit                                                                          #ClassElemNameNumber
    | LBRACK expressionSequence RBRACK                                                    #ClassElemNameComputed
    ;


importDecl
    : IMPORT source=STRING SEMI                                                           #ImportSideEffect
    | IMPORT clause=importClause FROM source=STRING SEMI                                  #ImportFrom
    ;

importClause
    : defId=ident (COMMA (ns=namespaceImport | named=namedImports))?                      #ImportDefaultClause
    | ns=namespaceImport                                                                  #ImportNamespaceClause
    | named=namedImports                                                                  #ImportNamedClause
    ;

namespaceImport
    : STAR AS local=ident                                                                 #ImportNamespaceSpec
    ;

namedImports
    : LBRACE RBRACE                                                                       #NamedImportsEmpty
    | LBRACE specs+=importSpec (COMMA specs+=importSpec)* COMMA? RBRACE                   #NamedImportsList
    ;

importSpec
    : imported=moduleExportName AS local=ident                                            #ImportSpecAlias
    | local=ident                                                                         #ImportSpecLocal
    ;

exportDecl
    : EXPORT STAR (AS exported=moduleExportName)? FROM source=STRING SEMI                 #ExportAll
    | EXPORT named=namedExports (FROM source=STRING)? SEMI                                #ExportNamed
    | EXPORT varStmt                                                                      #ExportVariable
    | EXPORT funcDecl                                                                     #ExportFunction
    | EXPORT classDecl                                                                    #ExportClass
    | EXPORT DEFAULT isAsync=ASYNC? FUNCTION isGen=STAR? id=ident? params=formalParameters body=functionBody #ExportDefaultFunction
    | EXPORT DEFAULT CLASS id=ident? (EXTENDS superClass=expression)? body=classBodyRule  #ExportDefaultClass
    | EXPORT DEFAULT expr=expression SEMI                                                 #ExportDefaultExpr
    ;

namedExports
    : LBRACE RBRACE                                                                       #NamedExportsEmpty
    | LBRACE specs+=exportSpec (COMMA specs+=exportSpec)* COMMA? RBRACE                   #NamedExportsList
    ;

exportSpec
    : local=moduleExportName (AS exported=moduleExportName)?                              #ExportSpecifier
    ;

moduleExportName
    : identifierName                                                                      #ModuleExportIdent
    | STRING                                                                              #ModuleExportString
    ;


expressionSequence
    : expression (COMMA expression)*                                                      #ExprSequence
    ;

expression
    : expression DOT prop=memberProperty                                                  #DotMemberExpression
    | expression OPTIONAL_CHAIN prop=memberProperty                                       #OptionalDotMemberExpression
    | expression opt=OPTIONAL_CHAIN? LBRACK index=expressionSequence RBRACK               #ComputedMemberExpression
    | expression opt=OPTIONAL_CHAIN? args=arguments                                       #CallExpression
    | expression quasi=templateLit                                                        #TaggedTemplateExpression
    | primaryExpression                                                                   #PrimaryExpr

    | expression op=(INCREMENT | DECREMENT)                                               #PostfixUpdateExpression

    | op=(BANG | TILDE | PLUS | MINUS | TYPEOF | VOID | DELETE) expression                #UnaryExpression
    | op=(INCREMENT | DECREMENT) expression                                               #PrefixUpdateExpression
    | AWAIT expression                                                                    #AwaitExpression
    | YIELD delegate=STAR? expression                                                     #YieldExpression

    | <assoc=right> expression op=EXPONENT expression                                     #ExponentiationExpression

    | expression op=(STAR | SLASH | PERCENT) expression                                   #MultiplicativeExpression

    | expression op=(PLUS | MINUS) expression                                             #AdditiveExpression

    | expression op=(LEFT_SHIFT | RIGHT_SHIFT | UNSIGNED_RIGHT_SHIFT) expression          #ShiftExpression
    | expression op=(LT | GT | LESS_EQUAL | GREATER_EQUAL | IN | INSTANCEOF) expression   #RelationalExpression

    | expression op=(EQUAL | NOT_EQUAL | STRICT_EQUAL | STRICT_NOT_EQUAL) expression      #EqualityExpression

    | expression op=BIT_AND expression                                                    #BitwiseAndExpression
    | expression op=BIT_XOR expression                                                    #BitwiseXorExpression
    | expression op=BIT_OR expression                                                     #BitwiseOrExpression
    | expression op=LOGICAL_AND expression                                                #LogicalAndExpression

    | expression op=(LOGICAL_OR | NULLISH_COALESCE) expression                            #LogicalOrNullishExpression

    | <assoc=right> expression QUESTION expression COLON expression                       #ConditionalExpression

    | <assoc=right> expression op=assignmentOperator expression                           #AssignmentExpression
    ;

memberProperty
    : identifierName                                                                      #MemberPropIdent
    | PRIVATE_IDENTIFIER                                                                  #MemberPropPrivate
    ;

assignmentOperator
    : op=( ASSIGN
         | PLUS_ASSIGN
         | MINUS_ASSIGN
         | MUL_ASSIGN
         | DIV_ASSIGN
         | MOD_ASSIGN
         | EXPONENT_ASSIGN
         | LEFT_SHIFT_ASSIGN
         | RIGHT_SHIFT_ASSIGN
         | UNSIGNED_RIGHT_SHIFT_ASSIGN
         | BIT_AND_ASSIGN
         | BIT_OR_ASSIGN
         | BIT_XOR_ASSIGN
         | LOGICAL_AND_ASSIGN
         | LOGICAL_OR_ASSIGN
         | NULLISH_ASSIGN
         )                                                                                #AssignOp
    ;


primaryExpression
    : arrowFunc                                                                           #ArrowFunctionExpr
    | NEW DOT prop=identifierName                                                         #NewTargetExpr
    | newExpr                                                                             #PrimaryNewExpr
    | basePrimary                                                                         #BasePrimaryExpr
    | YIELD                                                                               #BareYieldExpr
    ;

basePrimary
    : funcExpr                                                                            #BaseFunctionExpr
    | classExpr                                                                           #BaseClassExpr
    | IMPORT DOT prop=identifierName                                                      #ImportMetaExpr
    | IMPORT LPAREN src=argument (COMMA opts=argument)? COMMA? RPAREN                     #DynamicImportExpr
    | LPAREN expressionSequence RPAREN                                                    #ParenExpr
    | THIS                                                                                #ThisExpression
    | SUPER                                                                               #SuperExpression
    | ident                                                                               #BaseIdentifier
    | lit                                                                                 #BaseLiteral
    | arrayLit                                                                            #BaseArrayLiteral
    | objectLit                                                                           #BaseObjectLiteral
    | templateLit                                                                         #BaseTemplateLiteral
    ;

newExpr
    : NEW callee=newCallee args=arguments?                                                #NewExpression
    ;

newCallee
    : newCallee DOT prop=memberProperty                                                   #NewCalleeDotMember
    | newCallee LBRACK index=expressionSequence RBRACK                                    #NewCalleeComputedMember
    | NEW DOT prop=identifierName                                                         #NewCalleeNewTarget
    | NEW callee=newCallee args=arguments?                                                #NewCalleeNestedNew
    | basePrimary                                                                         #NewCalleeBase
    ;

arguments
    : LPAREN RPAREN                                                                       #ArgsEmpty
    | LPAREN args+=argument (COMMA args+=argument)* COMMA? RPAREN                         #ArgsList
    ;

argument
    : SPREAD expression                                                                   #SpreadArg
    | expression                                                                          #ExprArg
    ;

arrayLit
    : LBRACK items+=arrayItem* lastElem=arrayElement? RBRACK                              #ArrayExpression
    ;

arrayItem
    : elem=arrayElement COMMA                                                             #ArrayItemElement
    | COMMA                                                                               #ArrayItemHole
    ;

arrayElement
    : SPREAD expression                                                                   #SpreadArrayElem
    | expression                                                                          #ExprArrayElem
    ;

objectLit
    : LBRACE RBRACE                                                                       #ObjectEmpty
    | LBRACE props+=propertyAssignment (COMMA props+=propertyAssignment)* COMMA? RBRACE   #ObjectProps
    ;

propertyAssignment
    : SPREAD expression                                                                   #SpreadProperty
    | key=propertyName COLON val=expression                                               #KeyValueProperty
    | isAsync=ASYNC? isGen=STAR? key=propertyName params=formalParameters body=functionBody #MethodProperty
    | GET key=propertyName LPAREN RPAREN body=functionBody                                #GetterProperty
    | SET key=propertyName LPAREN param=formalParameter RPAREN body=functionBody          #SetterProperty
    | id=ident (ASSIGN defaultVal=expression)?                                            #ShorthandProperty
    ;

propertyName
    : identifierName                                                                      #PropNameIdent
    | STRING                                                                              #PropNameString
    | numericLit                                                                          #PropNameNumber
    | LBRACK expressionSequence RBRACK                                                    #PropNameComputed
    ;

templateLit
    : TEMPLATE_OPEN parts+=templatePart* TEMPLATE_CLOSE                                   #TemplateLiteral
    ;

templatePart
    : text=TEMPLATE_TEXT                                                                  #TemplateTextPart
    | TEMPLATE_EXPR_OPEN expr=expressionSequence RBRACE                                   #TemplateExprPart
    ;

lit
    : TRUE                                                                                #TrueLiteral
    | FALSE                                                                               #FalseLiteral
    | NULL                                                                                #NullLiteral
    | UNDEFINED                                                                           #UndefinedLiteral
    | STRING                                                                              #StringLiteral
    | numericLit                                                                          #NumericLitValue
    ;

numericLit
    : INTEGER                                                                             #IntegerLiteral
    | FLOAT                                                                               #FloatLiteral
    | HEX_NUMBER                                                                          #HexLiteral
    | OCTAL_NUMBER                                                                        #OctalLiteral
    | BINARY_NUMBER                                                                       #BinaryLiteral
    | BIGINT                                                                              #BigIntLiteral
    ;


ident
    : name=(IDENTIFIER | GET | SET | FROM | AS | OF)                                      #Identifier
    ;

identifierName
    : name=( IDENTIFIER
           | VAR | LET | CONST | FUNCTION | ASYNC | AWAIT | YIELD
           | CLASS | EXTENDS | SUPER | STATIC | GET | SET | THIS | NEW
           | IMPORT | EXPORT | DEFAULT | FROM | AS
           | IF | ELSE | SWITCH | CASE | BREAK | CONTINUE | FOR | WHILE | DO | RETURN | WITH | DEBUGGER
           | THROW | TRY | CATCH | FINALLY
           | DELETE | TYPEOF | INSTANCEOF | IN | OF | VOID
           | ENUM | IMPLEMENTS | INTERFACE | PACKAGE | PRIVATE | PROTECTED | PUBLIC
           | TRUE | FALSE | NULL | UNDEFINED
           )                                                                              #IdentifierNameNode
    ;
