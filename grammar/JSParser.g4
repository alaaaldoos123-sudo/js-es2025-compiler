parser grammar JSParser;

options { tokenVocab = JSLexer; }

// =============================================================================
// Program & Statements
// =============================================================================

program
    : statement* EOF
    ;

statement
    : blockStatement
    | variableStatement
    | emptyStatement
    | ifStatement
    | switchStatement
    | forStatement
    | whileStatement
    | doWhileStatement
    | withStatement
    | continueStatement
    | breakStatement
    | returnStatement
    | throwStatement
    | tryStatement
    | debuggerStatement
    | functionDeclaration
    | classDeclaration
    | importDeclaration
    | exportDeclaration
    | labeledStatement
    | expressionStatement
    ;

blockStatement
    : LBRACE statement* RBRACE
    ;

emptyStatement
    : SEMI
    ;

expressionStatement
    : expressionSequence SEMI
    ;

labeledStatement
    : identifier COLON statement
    ;

// =============================================================================
// Variables & Destructuring Bindings
// =============================================================================

variableStatement
    : variableDeclaration SEMI
    ;

variableDeclaration
    : variableModifier variableDeclaratorList
    ;

variableModifier
    : VAR
    | LET
    | CONST
    ;

variableDeclaratorList
    : variableDeclarator (COMMA variableDeclarator)*
    ;

variableDeclarator
    : bindingPattern (ASSIGN expression)?
    ;

bindingPattern
    : identifier
    | arrayBindingPattern
    | objectBindingPattern
    ;

arrayBindingPattern
    : LBRACK COMMA* RBRACK
    | LBRACK COMMA* restBindingElement RBRACK
    | LBRACK COMMA* bindingElement (COMMA+ bindingElement)* (COMMA+ restBindingElement | COMMA*) RBRACK
    ;

objectBindingPattern
    : LBRACE RBRACE
    | LBRACE bindingProperty (COMMA bindingProperty)* COMMA? RBRACE
    | LBRACE (bindingProperty COMMA)* restBindingElement RBRACE
    ;

bindingProperty
    : propertyName COLON bindingElement
    | identifier (ASSIGN expression)?
    ;

bindingElement
    : bindingPattern (ASSIGN expression)?
    ;

restBindingElement
    : SPREAD bindingPattern
    ;

// =============================================================================
// Control Flow & Error Handling
// =============================================================================

ifStatement
    : IF LPAREN expressionSequence RPAREN statement (ELSE statement)?
    ;

switchStatement
    : SWITCH LPAREN expressionSequence RPAREN LBRACE caseClause* defaultClause? caseClause* RBRACE
    ;

caseClause
    : CASE expressionSequence COLON statement*
    ;

defaultClause
    : DEFAULT COLON statement*
    ;

forStatement
    : FOR AWAIT LPAREN forInOfTarget OF expressionSequence RPAREN statement
    | FOR LPAREN forHeader RPAREN statement
    ;

forHeader
    : forInOfTarget (IN | OF) expressionSequence
    | variableDeclaration? SEMI expressionSequence? SEMI expressionSequence?
    | expressionSequence SEMI expressionSequence? SEMI expressionSequence?
    ;

forInOfTarget
    : variableModifier bindingPattern
    | bindingPattern
    | (identifier | THIS | LPAREN expressionSequence RPAREN) (DOT (identifierName | PRIVATE_IDENTIFIER) | LBRACK expressionSequence RBRACK)+
    | LPAREN expressionSequence RPAREN
    ;

whileStatement
    : WHILE LPAREN expressionSequence RPAREN statement
    ;

doWhileStatement
    : DO statement WHILE LPAREN expressionSequence RPAREN SEMI
    ;

withStatement
    : WITH LPAREN expressionSequence RPAREN statement
    ;

continueStatement
    : CONTINUE identifier? SEMI
    ;

breakStatement
    : BREAK identifier? SEMI
    ;

returnStatement
    : RETURN expressionSequence? SEMI
    ;

throwStatement
    : THROW expressionSequence SEMI
    ;

tryStatement
    : TRY blockStatement catchClause finallyClause?
    | TRY blockStatement finallyClause
    ;

catchClause
    : CATCH (LPAREN bindingPattern RPAREN)? blockStatement
    ;

finallyClause
    : FINALLY blockStatement
    ;

debuggerStatement
    : DEBUGGER SEMI
    ;

// =============================================================================
// Functions (Declarations, Expressions, Arrows, Async, Generators)
// =============================================================================

functionDeclaration
    : ASYNC? FUNCTION STAR? identifier formalParameters functionBody
    ;

functionExpression
    : ASYNC? FUNCTION STAR? identifier? formalParameters functionBody
    ;

arrowFunction
    : ASYNC? arrowParameters ARROW (functionBody | expression)
    ;

arrowParameters
    : identifier
    | formalParameters
    ;

formalParameters
    : LPAREN RPAREN
    | LPAREN restParameter RPAREN
    | LPAREN formalParameter (COMMA formalParameter)* (COMMA restParameter | COMMA?) RPAREN
    ;

formalParameter
    : bindingPattern (ASSIGN expression)?
    ;

restParameter
    : SPREAD bindingPattern
    ;

functionBody
    : LBRACE statement* RBRACE
    ;

// =============================================================================
// Classes
// =============================================================================

classDeclaration
    : CLASS identifier (EXTENDS expression)? classBody
    ;

classExpression
    : CLASS identifier? (EXTENDS expression)? classBody
    ;

classBody
    : LBRACE classElement* RBRACE
    ;

classElement
    : STATIC blockStatement                                                   #ClassStaticBlock
    | STATIC? ASYNC? STAR? classElementName formalParameters functionBody     #ClassMethod
    | STATIC? GET classElementName LPAREN RPAREN functionBody                 #ClassGetter
    | STATIC? SET classElementName LPAREN formalParameter RPAREN functionBody #ClassSetter
    | STATIC? classElementName (ASSIGN expression)? SEMI                      #ClassField
    | SEMI                                                                    #ClassEmptyElement
    ;

classElementName
    : identifierName
    | PRIVATE_IDENTIFIER
    | STRING
    | numericLiteral
    | LBRACK expressionSequence RBRACK
    ;

// =============================================================================
// Modules (Import / Export)
// =============================================================================

importDeclaration
    : IMPORT STRING SEMI                                                      #ImportSideEffect
    | IMPORT importClause FROM STRING SEMI                                    #ImportFrom
    ;

importClause
    : identifier (COMMA (namespaceImport | namedImports))?
    | namespaceImport
    | namedImports
    ;

namespaceImport
    : STAR AS identifier
    ;

namedImports
    : LBRACE RBRACE
    | LBRACE importSpecifier (COMMA importSpecifier)* COMMA? RBRACE
    ;

importSpecifier
    : moduleExportName AS identifier
    | identifier
    ;

exportDeclaration
    : EXPORT STAR (AS moduleExportName)? FROM STRING SEMI                                 #ExportAll
    | EXPORT namedExports (FROM STRING)? SEMI                                             #ExportNamed
    | EXPORT variableStatement                                                            #ExportVariable
    | EXPORT functionDeclaration                                                          #ExportFunction
    | EXPORT classDeclaration                                                             #ExportClass
    | EXPORT DEFAULT ASYNC? FUNCTION STAR? identifier? formalParameters functionBody      #ExportDefaultFunction
    | EXPORT DEFAULT CLASS identifier? (EXTENDS expression)? classBody                    #ExportDefaultClass
    | EXPORT DEFAULT expression SEMI                                                      #ExportDefaultExpr
    ;

namedExports
    : LBRACE RBRACE
    | LBRACE exportSpecifier (COMMA exportSpecifier)* COMMA? RBRACE
    ;

exportSpecifier
    : moduleExportName (AS moduleExportName)?
    ;

moduleExportName
    : identifierName
    | STRING
    ;

// =============================================================================
// Expressions (Single Direct Left-Recursive Rule — 12 Precedence Levels)
// =============================================================================

expressionSequence
    : expression (COMMA expression)*
    ;

expression
    // Level 1: Member access / Optional chaining / Indexing / Call / Tagged template & Primary
    : expression
        ( DOT (identifierName | PRIVATE_IDENTIFIER)
        | OPTIONAL_CHAIN (identifierName | PRIVATE_IDENTIFIER)
        | OPTIONAL_CHAIN? LBRACK expressionSequence RBRACK
        | OPTIONAL_CHAIN? arguments
        | templateLiteral
        )                                                                                 #MemberCallExpr
    | primaryExpression                                                                   #PrimaryExpr

    // Level 2: Postfix ++, -- (left-associative)
    | expression (INCREMENT | DECREMENT)                                                  #PostfixExpr

    // Level 3: Unary / Prefix (!, ~, +, -, ++, --, typeof, void, delete, await, yield, yield*)
    | ( BANG
      | TILDE
      | PLUS
      | MINUS
      | INCREMENT
      | DECREMENT
      | TYPEOF
      | VOID
      | DELETE
      | AWAIT
      | YIELD STAR?
      ) expression                                                                        #UnaryExpr

    // Level 4: Exponentiation ** (right-associative)
    | <assoc=right> expression EXPONENT expression                                        #ExponentiationExpr

    // Level 5: Multiplicative *, /, % (left-associative)
    | expression (STAR | SLASH | PERCENT) expression                                      #MultiplicativeExpr

    // Level 6: Additive +, - (left-associative)
    | expression (PLUS | MINUS) expression                                                #AdditiveExpr

    // Level 7: Shifts (<<, >>, >>>) and Relational (<, >, <=, >=, in, instanceof) (left-associative)
    | expression (LEFT_SHIFT | RIGHT_SHIFT | UNSIGNED_RIGHT_SHIFT) expression             #ShiftExpr
    | expression (LT | GT | LESS_EQUAL | GREATER_EQUAL | IN | INSTANCEOF) expression      #RelationalExpr

    // Level 8: Equality (==, !=, ===, !==) (left-associative)
    | expression (EQUAL | NOT_EQUAL | STRICT_EQUAL | STRICT_NOT_EQUAL) expression         #EqualityExpr

    // Level 9: Bitwise (&, ^, |) and Logical AND && (left-associative)
    | expression BIT_AND expression                                                       #BitwiseAndExpr
    | expression BIT_XOR expression                                                       #BitwiseXorExpr
    | expression BIT_OR expression                                                        #BitwiseOrExpr
    | expression LOGICAL_AND expression                                                   #LogicalAndExpr

    // Level 10: Logical OR || and Nullish Coalescing ?? (left-associative)
    | expression (LOGICAL_OR | NULLISH_COALESCE) expression                               #LogicalOrNullishExpr

    // Level 11: Ternary conditional ?: (right-associative)
    | <assoc=right> expression QUESTION expression COLON expression                       #TernaryExpr

    // Level 12: Assignment =, +=, -=, ... (right-associative)
    | <assoc=right> expression assignmentOperator expression                              #AssignmentExpr
    ;

assignmentOperator
    : ASSIGN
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
    ;

// =============================================================================
// Primary Expressions, New, Arguments, Literals, Objects, Arrays, Templates
// =============================================================================

primaryExpression
    : arrowFunction                                                                       #ArrowFunctionExpr
    | NEW DOT identifierName                                                              #NewTargetExpr
    | newExpression                                                                       #NewExpr
    | basePrimary                                                                         #BasePrimaryExpr
    | YIELD                                                                               #BareYieldExpr
    ;

basePrimary
    : functionExpression
    | classExpression
    | IMPORT DOT identifierName
    | IMPORT LPAREN argument (COMMA argument)? COMMA? RPAREN
    | LPAREN expressionSequence RPAREN
    | THIS
    | SUPER
    | identifier
    | literal
    | arrayLiteral
    | objectLiteral
    | templateLiteral
    ;

newExpression
    : NEW newCallee arguments?
    ;

newCallee
    : (NEW DOT identifierName | NEW newCallee arguments? | basePrimary)
      (DOT (identifierName | PRIVATE_IDENTIFIER) | LBRACK expressionSequence RBRACK)*
    ;

arguments
    : LPAREN RPAREN
    | LPAREN argument (COMMA argument)* COMMA? RPAREN
    ;

argument
    : SPREAD expression
    | expression
    ;

arrayLiteral
    : LBRACK COMMA* RBRACK
    | LBRACK COMMA* arrayElement (COMMA+ arrayElement)* COMMA* RBRACK
    ;

arrayElement
    : SPREAD expression
    | expression
    ;

objectLiteral
    : LBRACE RBRACE
    | LBRACE propertyAssignment (COMMA propertyAssignment)* COMMA? RBRACE
    ;

propertyAssignment
    : SPREAD expression                                                                   #SpreadProperty
    | propertyName COLON expression                                                       #KeyValueProperty
    | ASYNC? STAR? propertyName formalParameters functionBody                             #MethodProperty
    | GET propertyName LPAREN RPAREN functionBody                                         #GetterProperty
    | SET propertyName LPAREN formalParameter RPAREN functionBody                         #SetterProperty
    | identifier (ASSIGN expression)?                                                     #ShorthandProperty
    ;

propertyName
    : identifierName
    | STRING
    | numericLiteral
    | LBRACK expressionSequence RBRACK
    ;

templateLiteral
    : TEMPLATE_OPEN (TEMPLATE_TEXT | TEMPLATE_EXPR_OPEN expressionSequence RBRACE)* TEMPLATE_CLOSE
    ;

literal
    : TRUE
    | FALSE
    | NULL
    | UNDEFINED
    | STRING
    | numericLiteral
    ;

numericLiteral
    : INTEGER
    | FLOAT
    | HEX_NUMBER
    | OCTAL_NUMBER
    | BINARY_NUMBER
    | BIGINT
    ;

// =============================================================================
// Identifiers & Keyword Property Names
// =============================================================================

identifier
    : IDENTIFIER
    | GET
    | SET
    | FROM
    | AS
    | OF
    ;

identifierName
    : IDENTIFIER
    | VAR | LET | CONST | FUNCTION | ASYNC | AWAIT | YIELD
    | CLASS | EXTENDS | SUPER | STATIC | GET | SET | THIS | NEW
    | IMPORT | EXPORT | DEFAULT | FROM | AS
    | IF | ELSE | SWITCH | CASE | BREAK | CONTINUE | FOR | WHILE | DO | RETURN | WITH | DEBUGGER
    | THROW | TRY | CATCH | FINALLY
    | DELETE | TYPEOF | INSTANCEOF | IN | OF | VOID
    | ENUM | IMPLEMENTS | INTERFACE | PACKAGE | PRIVATE | PROTECTED | PUBLIC
    | TRUE | FALSE | NULL | UNDEFINED
    ;
