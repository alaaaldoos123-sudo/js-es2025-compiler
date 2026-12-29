lexer grammar JSLexer;

// 1. Reserved keywords (defined before IDENTIFIER to take precedence)
// Variables, functions, and async/generator keywords
VAR        : 'var' ;
LET        : 'let' ;
CONST      : 'const' ;
FUNCTION   : 'function' ;
ASYNC      : 'async' ;
AWAIT      : 'await' ;
YIELD      : 'yield' ;

// Classes and object-oriented keywords
CLASS      : 'class' ;
EXTENDS    : 'extends' ;
SUPER      : 'super' ;
STATIC     : 'static' ;
GET        : 'get' ;
SET        : 'set' ;
THIS       : 'this' ;
NEW        : 'new' ;

// ES Modules (import / export)
IMPORT     : 'import' ;
EXPORT     : 'export' ;
DEFAULT    : 'default' ;
FROM       : 'from' ;
AS         : 'as' ;

// Control flow statements
IF         : 'if' ;
ELSE       : 'else' ;
SWITCH     : 'switch' ;
CASE       : 'case' ;
BREAK      : 'break' ;
CONTINUE   : 'continue' ;
FOR        : 'for' ;
WHILE      : 'while' ;
DO         : 'do' ;
RETURN     : 'return' ;
WITH       : 'with' ;
DEBUGGER   : 'debugger' ;

// Error Handling
THROW      : 'throw' ;
TRY        : 'try' ;
CATCH      : 'catch' ;
FINALLY    : 'finally' ;

// Keyword operators
DELETE     : 'delete' ;
TYPEOF     : 'typeof' ;
INSTANCEOF : 'instanceof' ;
IN         : 'in' ;
OF         : 'of' ;
VOID       : 'void' ;

// Future reserved & strict-mode keywords
ENUM       : 'enum' ;
IMPLEMENTS : 'implements' ;
INTERFACE  : 'interface' ;
PACKAGE    : 'package' ;
PRIVATE    : 'private' ;
PROTECTED  : 'protected' ;
PUBLIC     : 'public' ;

// 2. Boolean and nullish literals (defined before IDENTIFIER)
TRUE      : 'true' ;
FALSE     : 'false' ;
NULL      : 'null' ;
UNDEFINED : 'undefined' ;

// 3. Comments and whitespace (routed to HIDDEN channel for parser consumption)
SINGLE_LINE_COMMENT : '//' ~[\r\n\u2028\u2029]* -> channel(HIDDEN) ;
MULTI_LINE_COMMENT : '/*' .*? '*/'                        -> channel(HIDDEN) ;
UNCLOSED_COMMENT   : '/*' ( ~'*' | '*'+ ~[*/] )* '*'* EOF ;

WS : [ \t\r\n\f\u000B\u00A0\u2028\u2029]+ -> channel(HIDDEN) ;

// 4. Operators and punctuation (ordered longest-first to enforce maximal munch)
UNSIGNED_RIGHT_SHIFT_ASSIGN : '>>>=' ;

STRICT_EQUAL         : '===' ;
STRICT_NOT_EQUAL     : '!==' ;
UNSIGNED_RIGHT_SHIFT : '>>>' ;
LEFT_SHIFT_ASSIGN    : '<<=' ;
RIGHT_SHIFT_ASSIGN   : '>>=' ;
EXPONENT_ASSIGN      : '**=' ;
LOGICAL_AND_ASSIGN   : '&&=' ;
LOGICAL_OR_ASSIGN    : '||=' ;
NULLISH_ASSIGN       : '??=' ;
SPREAD               : '...' ;

ARROW                : '=>' ;
EQUAL                : '==' ;
NOT_EQUAL            : '!=' ;
LESS_EQUAL           : '<=' ;
GREATER_EQUAL        : '>=' ;
LEFT_SHIFT           : '<<' ;
RIGHT_SHIFT          : '>>' ;
EXPONENT             : '**' ;
INCREMENT            : '++' ;
DECREMENT            : '--' ;
LOGICAL_AND          : '&&' ;
LOGICAL_OR           : '||' ;
NULLISH_COALESCE     : '??' ;
OPTIONAL_CHAIN       : '?.' ;
PLUS_ASSIGN          : '+=' ;
MINUS_ASSIGN         : '-=' ;
MUL_ASSIGN           : '*=' ;
DIV_ASSIGN           : '/=' ;
MOD_ASSIGN           : '%=' ;
BIT_AND_ASSIGN       : '&=' ;
BIT_OR_ASSIGN        : '|=' ;
BIT_XOR_ASSIGN       : '^=' ;

LPAREN               : '(' ;
RPAREN               : ')' ;
LBRACE               : '{' { if (!_modeStack.isEmpty()) pushMode(DEFAULT_MODE); } ;
RBRACE               : '}' { if (!_modeStack.isEmpty()) popMode(); } ;
LBRACK               : '[' ;
RBRACK               : ']' ;
SEMI                 : ';' ;
COMMA                : ',' ;
DOT                  : '.' ;
COLON                : ':' ;
QUESTION             : '?' ;
ASSIGN               : '=' ;
LT                   : '<' ;
GT                   : '>' ;
BANG                 : '!' ;
TILDE                : '~' ;
PLUS                 : '+' ;
MINUS                : '-' ;
STAR                 : '*' ;
SLASH                : '/' ;
PERCENT              : '%' ;
BIT_AND              : '&' ;
BIT_OR               : '|' ;
BIT_XOR              : '^' ;


// 5. Numeric literals (integer, float, scientific, hex, octal, binary, BigInt)
BIGINT
    : DecIntLiteral 'n'
    | '0' [xX] HexDigits 'n'
    | '0' [oO] OctDigits 'n'
    | '0' [bB] BinDigits 'n'
    ;

HEX_NUMBER    : '0' [xX] HexDigits ;
OCTAL_NUMBER  : '0' [oO] OctDigits ;
BINARY_NUMBER : '0' [bB] BinDigits ;

FLOAT
    : DecIntLiteral '.' DecDigits? ExponentPart?
    | '.' DecDigits ExponentPart?
    | DecIntLiteral ExponentPart
    ;

INTEGER : DecIntLiteral ;

// 6. Single-line string literals (with escapes and line continuations)
STRING
    : '"'  DoubleStringChar* '"'
    | '\'' SingleStringChar* '\''
    ;

UNCLOSED_STRING
    : '"'  DoubleStringChar* '\\'?
    | '\'' SingleStringChar* '\\'?
    ;

// 7. Template literals (multiline strings with embedded ${...} expressions)
TEMPLATE_OPEN : '`' -> pushMode(TEMPLATE) ;

// 8. Identifiers and private class fields
IDENTIFIER         : IdentifierStart IdentifierPart* ;
PRIVATE_IDENTIFIER : '#' IdentifierStart IdentifierPart* ;

// 9. Catch-all rule for invalid characters (reported as lexical errors)
UNEXPECTED_CHAR : . ;

// Helper fragments
fragment DecDigit      : [0-9] ;
fragment NonZeroDigit  : [1-9] ;
fragment DecDigits     : DecDigit ('_'? DecDigit)* ;
fragment DecIntLiteral : '0' | NonZeroDigit ('_'? DecDigit)* ;

fragment HexDigit      : [0-9a-fA-F] ;
fragment HexDigits     : HexDigit ('_'? HexDigit)* ;

fragment OctDigit      : [0-7] ;
fragment OctDigits     : OctDigit ('_'? OctDigit)* ;

fragment BinDigit      : [01] ;
fragment BinDigits     : BinDigit ('_'? BinDigit)* ;

fragment ExponentPart  : [eE] [+-]? DecDigits ;

fragment LineContinuation : '\\' ( '\r\n' | [\r\n\u2028\u2029] ) ;
fragment EscapeSequence   : '\\' ~[\r\n\u2028\u2029] ;

fragment DoubleStringChar
    : ~["\\\r\n\u2028\u2029]
    | LineContinuation
    | EscapeSequence
    ;

fragment SingleStringChar
    : ~['\\\r\n\u2028\u2029]
    | LineContinuation
    | EscapeSequence
    ;

fragment IdentifierStart : [a-zA-Z_$\p{L}] ;
fragment IdentifierPart  : [a-zA-Z0-9_$\p{L}\p{Mn}\p{Mc}\p{Nd}\p{Pc}] ;

// Dedicated lexer mode for template literals and nested ${...} expressions
mode TEMPLATE;

TEMPLATE_CLOSE     : '`'  -> popMode ;
TEMPLATE_EXPR_OPEN : '${' -> pushMode(DEFAULT_MODE) ;

UNCLOSED_TEMPLATE
    : ( '\\' . | ~[`\\$] | '$' { _input.LA(1) != '{' }? )* '\\'? EOF -> popMode
    ;

TEMPLATE_TEXT
    : ( '\\' . | ~[`\\$] | '$' { _input.LA(1) != '{' }? )+
    ;
