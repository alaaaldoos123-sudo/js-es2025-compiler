import "polyfill";
import defaultExport from "./default.js";
import * as ns from "./namespace.js";
import { foo, bar as baz, "str-name" as strAlias } from "./named.js";
import mainDef, { helper } from "./combo.js";

export * from "./reexport.js";
export * as allUtils from "./utils.js";
export { foo, baz as exportedBaz };
export { ext } from "./external.js";
export const version = 2_025;
export function greet(name) {
    return `Hello, ${name}!`;
}
export class Box {
    constructor(v) {
        this.v = v;
    }
}
export default function (x) {
    return new.target ? this : x;
}

const metaUrl = import.meta.url;
const lazyMod = import("./lazy.js");
const tagged = sql`SELECT * FROM users WHERE id = ${version} AND active = ${true}`;
const sparse = [1, , 3, ...others];
const literals = [
    true,
    false,
    null,
    undefined,
    42,
    3.14_15,
    0xFF_00,
    0o755,
    0b1010_0101,
    9007199254740993n,
    "hello\nworld"
];
