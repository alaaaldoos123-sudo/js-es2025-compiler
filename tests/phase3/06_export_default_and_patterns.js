(function () {
    return 1;
})();

(() => {
    return 2;
})();

(async function () {
    await Promise.resolve(3);
})();

const nestedNew = new new Factory()(10, 20);
const memberNew = new pkg.sub[0].Widget("ok");

const [[x1, x2], { deep: { val = 7 } }] = input;
const emptyArr = [];
const emptyObj = {};
const trailingComma = [1, 2,];
const holesOnly = [,,];

export default class Service {
    ;
    static tag = "v1";
    run(arg) {
        return arg;
    }
}
