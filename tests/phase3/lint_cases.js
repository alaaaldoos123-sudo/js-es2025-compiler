// 1. const without initializer (expected: const-init)
const missingInit;

// 2. Reassignment to const variable (expected: 3x no-const-assign)
const limit = 10;
limit = 20;
limit += 5;
limit++;

// Valid shadowing and property mutation (expected: 0 errors)
{
    let limit = 1;
    limit = 2;
    limit++;
}
const box = { count: 0 };
box.count = 1;

// 3. return outside function (expected: illegal-return)
return 123;

// 4. break / continue outside loop or switch (expected: illegal-break, illegal-continue)
break;
continue;

// Valid loop & switch control flow + for-of const without '=' (expected: 0 errors)
const items = [1, 2, 3];
for (const item of items) {
    if (item === 2) continue;
    break;
}
switch (limit) {
    case 10:
        break;
}

// 5. await outside async + reset inside nested regular function + for await
function syncFn() {
    await task();
}

async function outerAsync(stream) {
    await ok();
    for await (const chunk of stream) {
        box.count += chunk;
    }
    function innerSync() {
        await bad();
    }
}

function badForAwait(stream) {
    for await (const chunk of stream) {
        box.count += chunk;
    }
}

// 6. yield outside generator + reset inside nested regular function
function normalFn() {
    yield 1;
}

function* outerGen() {
    yield 1;
    function innerNonGen() {
        yield 2;
    }
}
