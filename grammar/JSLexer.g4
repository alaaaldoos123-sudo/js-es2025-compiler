lexer grammar JSLexer;

//(نضعها قبل المعرّفات لكي لا تُقرأ كأسماء متغيرات) 1. الكلمات المحجوزة والقيم الثابتة طبعا هون حاولنا نضمن كل الكلمات المحجوزة في جافا سكربت
// المتغيرات والتوابع والعمليات غير المتزامبة
VAR        : 'var' ;
LET        : 'let' ;
CONST      : 'const' ;
FUNCTION   : 'function' ;
ASYNC      : 'async' ;
AWAIT      : 'await' ;
YIELD      : 'yield' ;

// هي هون الكلاسات والبرمجة غرضية التوجه
CLASS      : 'class' ;
EXTENDS    : 'extends' ;
SUPER      : 'super' ;
STATIC     : 'static' ;
GET        : 'get' ;
SET        : 'set' ;
THIS       : 'this' ;
NEW        : 'new' ;

// عندنا هون الاستيرات والتصدير (Modules)
IMPORT     : 'import' ;
EXPORT     : 'export' ;
DEFAULT    : 'default' ;
FROM       : 'from' ;
AS         : 'as' ;

//هون تعليمات التحكم بالمسار والشروط والحلقات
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

// العمليات المكتوبة ككلمات محجوزة
DELETE     : 'delete' ;
TYPEOF     : 'typeof' ;
INSTANCEOF : 'instanceof' ;
IN         : 'in' ;
OF         : 'of' ;
VOID       : 'void' ;

// كلمات محجوزة للاستخدام المستقبلي والوضع الصارم
ENUM       : 'enum' ;
IMPLEMENTS : 'implements' ;
INTERFACE  : 'interface' ;
PACKAGE    : 'package' ;
PRIVATE    : 'private' ;
PROTECTED  : 'protected' ;
PUBLIC     : 'public' ;

// 2. القيم المنطقية والقيم الفارغة (عرفناها  كمانً قبل المعرّفات)
TRUE      : 'true' ;
FALSE     : 'false' ;
NULL      : 'null' ;
UNDEFINED : 'undefined' ;

// 3. التعليقات والمسافات الفارغة (نوجّهها للقناة المخفية HIDDEN لنتجاهلها في المرحلة الثانية)
SINGLE_LINE_COMMENT : '//' ~[\r\n\u2028\u2029]* -> channel(HIDDEN) ;
MULTI_LINE_COMMENT : '/*' .*? '*/'                        -> channel(HIDDEN) ;
UNCLOSED_COMMENT   : '/*' ( ~'*' | '*'+ ~[*/] )* '*'* EOF ;

WS : [ \t\r\n\f\u000B\u00A0\u2028\u2029]+ -> channel(HIDDEN) ;

// 4. العمليات الحسابية والمنطقية وعلامات الترقيم (مرتبة من الأطول للأقصر لمنع التقطيع الخاطئ)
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


// 5. الأرقام بجميع صيغها (صحيحة، عشرية، علمية، ست عشرية، ثمانية، ثنائية، وكبيرة BigInt)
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

// 6. السلاسل النصية أحادية السطر (مع دعم محارف الهروب واستمرارية السطر عبر \)
STRING
    : '"'  DoubleStringChar* '"'
    | '\'' SingleStringChar* '\''
    ;

UNCLOSED_STRING
    : '"'  DoubleStringChar* '\\'?
    | '\'' SingleStringChar* '\\'?
    ;

// 7. القوالب النصية متعددة الأسطر (Template Literals) باستخدام وضع مستقل
TEMPLATE_OPEN : '`' -> pushMode(TEMPLATE) ;

// 8. المعرّفات وأسماء المتغيرات والحقول الخاصة
IDENTIFIER         : IdentifierStart IdentifierPart* ;
PRIVATE_IDENTIFIER : '#' IdentifierStart IdentifierPart* ;

// 9. القاعدة الشاملة لالتقاط أي محرف غريب أو غير مسموح كخطأ معجمي
UNEXPECTED_CHAR : . ;

// الأجزاء المساعدة (Fragments) لتنظيم القواعد ومنع التكرار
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

// وضع القوالب النصية (TEMPLATE Mode) لمعالجة النصوص متعددة الأسطر والتعابير المضمنة
mode TEMPLATE;

TEMPLATE_CLOSE     : '`'  -> popMode ;
TEMPLATE_EXPR_OPEN : '${' -> pushMode(DEFAULT_MODE) ;

UNCLOSED_TEMPLATE
    : ( '\\' . | ~[`\\$] | '$' { _input.LA(1) != '{' }? )* '\\'? EOF -> popMode
    ;

TEMPLATE_TEXT
    : ( '\\' . | ~[`\\$] | '$' { _input.LA(1) != '{' }? )+
    ;
