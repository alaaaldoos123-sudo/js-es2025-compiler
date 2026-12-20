// Phase 2 Valid Suite: Declarations, Control Flow, Classes (#private), and All Function Forms
import defaultHelper, { format as fmt } from "./helpers.js";

// 1. Variable declarations & destructuring
const BASE = 10;
let total = 0, step = 1;
var legacy = "ok";
const [first, , third = 3, ...tail] = [1, 2, 3, 4, 5];
const { name, meta: { active = true }, ...restMeta } = { name: "es2025", meta: {}, tag: "v1" };

// 2. Control flow (if / else if / else, switch, for, for..in, for..of, while, do..while)
if (total > BASE) {
    legacy = "high";
} else if (total === BASE) {
    legacy = "equal";
} else {
    legacy = "low";
}

switch (legacy) {
    case "high":
        total += 2;
        break;
    case "low":
        total += 1;
        break;
    default:
        break;
}

for (let i = 0, j = 3; i < j; i++, j--) {
    total += i;
}

const record = { a: 1, b: 2 };
for (const key in record) {
    total += record[key];
}

for (const value of [10, 20, 30]) {
    if (value === 20) {
        continue;
    }
    total += value;
}

while (step > 0) {
    step--;
}

do {
    step++;
} while (step < 1);

// 3. Error handling (try / catch / finally & optional catch binding)
try {
    if (total < 0) {
        throw new Error("negative total");
    }
} catch (err) {
    total = 0;
} finally {
    legacy = fmt(defaultHelper(total));
}

try {
    total += 1;
} catch {
    total = -1;
}

// 4. Classes with inheritance, static block, getters/setters, and #private members
class BaseCounter {
    #count = 0;
    static version = 2025;

    static {
        this.initialized = true;
    }

    constructor(initial = 0) {
        this.#count = initial;
    }

    get value() {
        return this.#count;
    }

    set value(next) {
        this.#count = next ?? 0;
    }

    #incrementBy(delta) {
        this.#count += delta;
        return this.#count;
    }

    add(delta = 1) {
        return this.#incrementBy(delta);
    }
}

class NamedCounter extends BaseCounter {
    label = "default";

    constructor(label, initial) {
        super(initial);
        this.label = label;
    }
}

// 5. All required function forms
// Named function declaration
function greet(person = "world", ...extras) {
    return `Hello, ${person}! (${extras.length})`;
}

// Anonymous & named function expressions
const square = function(n) {
    return n * n;
};
const factorial = function fact(n) {
    return n <= 1 ? 1 : n * fact(n - 1);
};

// Arrow functions (single param, parenthesized, expression body, block body)
const double = x => x * 2;
const makePoint = (x, y) => ({ x, y });
const clamp = (n, min, max) => {
    if (n < min) {
        return min;
    }
    if (n > max) {
        return max;
    }
    return n;
};

// Async functions, async arrow functions, await, and for await..of
async function fetchAll(stream) {
    const out = [];
    for await (const chunk of stream) {
        out.push(await chunk?.read());
    }
    return out;
}
const fetchOne = async id => await Promise.resolve({ id });

// Generator functions, async generators, yield, and yield*
function* range(limit) {
    yield;
    for (let i = 0; i < limit; i++) {
        yield i;
    }
}
function* delegate(limit) {
    yield* range(limit);
}
async function* asyncGen(items) {
    for (const item of items) {
        yield await item;
    }
}

// Higher-order functions
function applyTwice(fn, value) {
    return fn(fn(value));
}
const makeAdder = a => b => a + b;
const addFive = makeAdder(5);
const result = applyTwice(addFive, BASE);

// IIFEs (classic, arrow, async)
const iife1 = (function() {
    return square(3);
})();
const iife2 = (() => double(4))();
const iife3 = (async function() {
    return await fetchOne(1);
})();

export { NamedCounter, greet, factorial, clamp, fetchAll, delegate, asyncGen, result, iife1, iife2, iife3 };
