let leftAdd = 1 + 2 + 3;
let rightExp = 2 ** 3 ** 2;
let a = 0, b = 0, c = 1;
a = b = 3;

let logicalAnd = a && b;
let logicalOr = a || b;
let nullish = a ?? c;
let precedenceMix = a || b && c;

let unaryVals = [-a, !b, ~c, typeof a, void 0, delete obj.key];
let updates = [++a, --b, a++, b--];
let ternary = a ? 1 : b ? 2 : 3;
let chain = obj.prop?.nested[0](1, 2, ...args);
let instance = new CustomType(a, b);
let seq = (a = 1, b = 2, a + b);
let bits = (a << 2) + (b >> 1) + (c >>> 1) + (a & b ^ c | 1);
let cmp = (a < b) == (c >= 0) && (a instanceof CustomType) && ("k" in obj);
