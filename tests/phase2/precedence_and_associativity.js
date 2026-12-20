// Phase 2 Precedence & Associativity Suite (All 12 Expression Levels)

// Level 1: Primary, grouping, member access, indexing, call, optional chain, new
const chain = a.b[0](1).c;
const opt = user?.profile?.getName?.();
const inst = new Box(10).value;

// Level 2 & 3: Postfix ++/-- (stronger) vs Unary/Prefix (!, ~, +, -, ++, --, typeof, void, delete, await)
const postVsPre = !a++ + ++a.b;
const unaryOps = typeof x + ~y + -z + +w;

// Level 4: Exponentiation ** (right-associative: 2 ** (3 ** 2))
const power = 2 ** 3 ** 2;

// Level 5 & 6: Multiplicative (*, /, %) and Additive (+, -) (left-associative)
const mulDiv = 8 / 4 / 2;
const addSub = 10 - 4 - 3;
const arithmetic = 1 + 2 * 3 - 4 / 2 % 3;

// Level 7 & 8: Shifts (<<, >>, >>>), Relational (<, >, <=, >=, in, instanceof), Equality (==, !=, ===, !==)
const shiftRelEq = (1 << 2) < 10 && x instanceof Array === (k in obj);
const eqPrecedence = 10 < 1 << 2;

// Level 9 & 10: Bitwise (&, ^, |), Logical AND (&&), Logical OR (||), Nullish Coalescing (??)
const bitwiseAndOr = a || b && c;
const bitwiseMix = a && b | c ^ d & e;
const nullish = first ?? second || third;

// Level 11: Ternary conditional ?: (right-associative: a ? 1 : (b ? 2 : 3))
const ternary = a ? 1 : b ? 2 : 3;

// Level 12: Assignment operators (right-associative: a = (b = 3))
a = b = 3;
x += y ??= 10;
