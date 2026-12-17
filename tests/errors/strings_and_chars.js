// Lexical error test: unclosed strings and unexpected characters
const validBefore = 42;
const badString = "this string never closes
const afterBadString = 'single unclosed;
const badSymbol = @;
const standaloneHash = # 123;
