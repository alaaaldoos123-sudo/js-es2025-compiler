async function fetchData(url, { retries = 3, ...opts } = {}) {
    const res = await load(url, opts);
    return res;
}

function* range(start, end) {
    for (let i = start; i < end; i++) {
        yield i;
    }
    yield* extra();
    yield;
}

async function* asyncGen() {
    yield await step();
}

const namedExpr = function fact(n) {
    return n <= 1 ? 1 : n * fact(n - 1);
};

const anonExpr = function (a, ...rest) {
    return [a, ...rest];
};

const doubleVal = x => x * 2;
const addAsync = async (x, y = 10) => {
    const total = await compute(x + y);
    return total;
};

class Base {
    static version = 1;
    static {
        Base.version += 1;
    }
    #secret = 42;
    constructor(name) {
        this.name = name;
    }
    get secret() {
        return this.#secret;
    }
    set secret(val) {
        this.#secret = val;
    }
    static create(n) {
        return new Base(n);
    }
    ["computed" + "Method"]() {
        return this.#secret;
    }
}

class Child extends Base {
    constructor(name) {
        super(name);
    }
    describe() {
        return `Child(${super.secret}): ${this.name}`;
    }
}

const AnonClass = class {
    value = 99;
};

const [first, , third = 30, ...tail] = [1, 2, 3, 4];
const { alpha, beta: renamed = 5, ...restObj } = source;

const record = {
    first,
    key: "val",
    ["dyn" + 1]: 100,
    ...restObj,
    method(a) {
        return a;
    },
    get info() {
        return `info=${first}`;
    },
    set info(v) {
        this.v = v;
    }
};
