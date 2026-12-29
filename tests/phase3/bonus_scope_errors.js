let a = 10;
let b = a + c;

let x = 1;
let x = 2;

function compute(p, q) {
    let p = 5;
    let local = p + q + unknownVar;
    {
        let local = 99;
        console.log(local);
    }
    const obj = { nonCheckedKey: local };
    return obj.nonCheckedProp;
}

compute(a, x);
