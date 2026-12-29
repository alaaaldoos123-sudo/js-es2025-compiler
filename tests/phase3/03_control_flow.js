;
debugger;

let count = 0;
if (count === 0) {
    count += 1;
} else if (count === 1) {
    count += 2;
} else {
    count = 0;
}

while (count < 3) {
    count++;
}

do {
    count--;
} while (count > 0);

for (let i = 0; i < 5; i++) {
    if (i === 2) continue;
    if (i === 4) break;
}

let j = 0;
for (j = 1; j < 3; j++) {
    count += j;
}

for (;;) {
    break;
}

const obj = { a: 1, b: 2 };
for (let k in obj) {
    count += 1;
}

const list = [10, 20];
for (const item of list) {
    count += item;
}

async function consume(stream) {
    for await (const chunk of stream) {
        count += chunk;
    }
}

outer: for (let x = 0; x < 2; x++) {
    for (let y = 0; y < 2; y++) {
        if (x === y) break outer;
    }
}

switch (count) {
    case 1:
        count = 10;
        break;
    default:
        count = 20;
        break;
    case 2:
        count = 30;
        break;
}

try {
    throw new Error("boom");
} catch (err) {
    count = -1;
} finally {
    count = 0;
}

try {
    count += 1;
} catch {
    count = 0;
}

try {
    count += 2;
} finally {
    count += 3;
}

with (obj) {
    count = a;
}
