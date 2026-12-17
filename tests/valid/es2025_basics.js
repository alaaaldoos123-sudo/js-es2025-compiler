// Valid ECMAScript 2025 lexical features test suite
import defaultExport, { helper as h } from "./module.js";

/* Multi-line block comment
   spanning multiple lines */
const MILLION = 1_000_000;
let hex = 0xFF_EC;
let oct = 0o7_5_5;
let bin = 0b1010_0101;
const big = 9_007_199_254_740_991n;
const hexBig = 0x1f_an;

let f1 = 3.14_15;
let f2 = .5;
let f3 = 10.;
let f4 = 1e-5;
let f5 = 2.5E+3;

var flags = true || false && null !== undefined;

class Counter {
    #value = 0;
    static version = 1;

    get current() {
        return this.#value;
    }

    set current(next) {
        this.#value = next ?? 0;
    }
}

async function* fetchItems(items) {
    for (const item of items) {
        const res = await Promise.resolve(item?.id ?? 0);
        yield res;
    }
}

const arrow = (a, ...rest) => {
    let x = a ** 2;
    x >>>= 1;
    x ??= 10;
    x &&= 5;
    x ||= 1;
    return [x, ...rest];
};

export { Counter, fetchItems, arrow };
