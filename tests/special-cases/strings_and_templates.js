// Special lexical cases: strings, escapes, line continuations, template modes, Unicode/$ identifiers
const $t = 'It\'s a "beautiful" day';
const $s = "Single 'quote' inside \"double\" quotes";

const continuedDouble = "line one \
line two \
line three";

const continuedSingle = 'alpha \
beta';

const simpleTemplate = `Line 1
Line 2 with \`escaped\` backticks and $5 literal`;

const interpolatedTemplate = `User: ${$t}, Nested Obj: ${ { a: 1, b: 2 }.a }, Nested Template: ${ `inner ${1 + 2}` }!`;

const π = 3.14159;
const café = 42;
const memberCall = 10..toString();
