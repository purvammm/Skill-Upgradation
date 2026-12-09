// JavaScript "what does it print?" snippets for the theory companion.
// The build runs each block between //@js ID and //@end on its own with Node.js
// and prints the real output under it.

//@js JS01
console.log(a);            // var is hoisted and set to undefined
var a = 5;
console.log(hello());      // function declarations are hoisted with their body
function hello() { return "hoisted function"; }
try {
  console.log(b);          // let/const are hoisted but stay in the "temporal dead zone"
  let b = 10;
} catch (e) {
  console.log(e.name + ": " + e.message);
}
try {
  greet();                 // a function EXPRESSION assigned to var: only the var is hoisted
  var greet = function () { return "hi"; };
} catch (e) {
  console.log(e.name + ": greet is not a function yet");
}
//@end

//@js JS02
function makeCounter() {
  let count = 0;                       // private: only the inner functions can see it
  return { inc: () => ++count, get: () => count };
}
const c1 = makeCounter(), c2 = makeCounter();
c1.inc(); c1.inc(); c2.inc();
console.log(c1.get(), c2.get());       // each call made its own closure

const fns = [];
for (var i = 0; i < 3; i++) fns.push(() => i);      // one shared i
console.log(fns.map(f => f()).join(","));
const fns2 = [];
for (let j = 0; j < 3; j++) fns2.push(() => j);     // a new j for each iteration
console.log(fns2.map(f => f()).join(","));
//@end

//@js JS03
console.log("1 sync");
setTimeout(() => console.log("5 timeout (macrotask)"), 0);
Promise.resolve().then(() => console.log("3 promise.then (microtask)"));
queueMicrotask(() => console.log("4 queueMicrotask"));
(async () => {
  console.log("2 async function body runs synchronously until await");
  await null;
  console.log("4b after await (microtask)");
})();
console.log("2b sync end");
//@end

//@js JS04
const wait = (ms, v) => new Promise(res => setTimeout(() => res(v), ms));
const fail = (ms, msg) => new Promise((_, rej) => setTimeout(() => rej(new Error(msg)), ms));

async function main() {
  const one = await wait(20, "first");
  console.log(one);
  const both = await Promise.all([wait(30, "a"), wait(10, "b")]);     // waits for all, keeps order
  console.log(both.join(" "));
  try {
    await Promise.all([wait(10, "x"), fail(5, "service down")]);        // fails fast
  } catch (e) {
    console.log("caught: " + e.message);
  }
  const settled = await Promise.allSettled([wait(5, "ok"), fail(5, "bad")]);
  console.log(settled.map(s => s.status).join(" "));
  console.log(await Promise.race([wait(30, "slow"), wait(5, "fast")]));
}
main();
//@end

//@js JS05
console.log(1 == "1", 1 === "1", null == undefined, null === undefined);
console.log(0 == "", false == "0", NaN == NaN, Number.isNaN(NaN));
console.log(typeof null, typeof [], Array.isArray([]), typeof function () {});
console.log("5" + 3, "5" - 3, "5" * "2", [] + [], [1, 2] + [3]);
console.log(0.1 + 0.2 === 0.3, Math.abs(0.1 + 0.2 - 0.3) < Number.EPSILON);
console.log(!!"", !!"0", !!0, !![], !!{});
//@end

//@js JS06
"use strict";
const user = {
  name: "Asha",
  regular() { return this.name; },          // this = the object before the dot
  arrow: () => typeof this,                 // arrow functions take this from the outer scope
  later() { return [1].map(() => this.name)[0]; },   // arrow inside a method: the method's this
};
console.log(user.regular(), user.arrow(), user.later());
const loose = user.regular;
try { console.log(loose()); } catch (e) { console.log("detached method: this is undefined in strict code"); }
console.log(loose.call({ name: "Ravi" }), user.regular.bind({ name: "Neha" })());
//@end

//@js JS07
const emp = { id: 7, name: "Ravi", dept: { name: "Eng" }, skills: ["Java", "SQL"] };
const { name, dept: { name: deptName }, skills: [first, ...rest], salary = 50000 } = emp;
console.log(name, deptName, first, rest, salary);
const copy = { ...emp, name: "Ravi K" };      // shallow copy, then override
copy.dept.name = "Sales";                      // nested object is shared
console.log(copy.name, emp.name, emp.dept.name);
const nums = [5, 1, 8, 3];
console.log(Math.max(...nums), [...nums, 9].length, nums.sort().join(","), [10, 9, 1].sort().join(","));
console.log([10, 9, 1].sort((x, y) => x - y).join(","));
console.log(nums.map(x => x * 2), nums.filter(x => x > 2), nums.reduce((s, x) => s + x, 0));
console.log(emp?.address?.city ?? "no city", 0 || "fallback", 0 ?? "fallback");
//@end

//@js JS08
class Account {
  #balance = 0;                               // private field
  static count = 0;
  constructor(owner) { this.owner = owner; Account.count++; }
  deposit(x) { if (x <= 0) throw new RangeError("amount must be positive"); this.#balance += x; return this; }
  get balance() { return this.#balance; }
}
class Savings extends Account {
  constructor(owner, rate) { super(owner); this.rate = rate; }
  interest() { return this.balance * this.rate; }
}
const s = new Savings("Asha", 0.05).deposit(1000).deposit(1000);
console.log(s.balance, s.interest(), Account.count, s instanceof Account);
console.log(Object.getPrototypeOf(Savings.prototype) === Account.prototype);
try { s.deposit(-5); } catch (e) { console.log(e.name + ": " + e.message); }
//@end
