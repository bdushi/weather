import assert from "node:assert/strict";
import { registerHooks } from "node:module";
import { DatabaseSync } from "node:sqlite";
import { test } from "node:test";
import { APPS } from "../src/apps.js";

const cloudflare = "export class DurableObject { constructor(ctx, env) { this.ctx = ctx; this.env = env; } }";
registerHooks({
  resolve: (name, context, next) =>
    name === "cloudflare:workers" ? { url: `data:text/javascript,${encodeURIComponent(cloudflare)}`, shortCircuit: true } : next(name, context),
});
const { Quota } = await import("../src/quota.js");

const RESERVED = 100;
const limits = { questionsPerDay: 3, offTopicPerDay: 2, tokensPerDay: 50, tokensPerMonth: 120 };

function quota(tokensPerDay = { free: 1_000, subscriber: 1_000 }) {
  const database = new DatabaseSync(":memory:");
  const exec = (sql, ...values) => {
    const rows = database.prepare(sql).all(...values);
    return { toArray: () => rows };
  };
  const it = new Quota({ storage: { sql: { exec } } }, { TOKENS_PER_DAY: tokensPerDay });
  const ask = (day, { user = "a", plan = "free", tokens = 10, outcome = "answered" } = {}) => {
    const refused = it.reserve(day, user, plan, RESERVED, limits);
    if (!refused) it.settle(day, user, plan, { reserved: RESERVED, used: tokens, userTokens: tokens, outcome });
    return refused;
  };
  return { ask, reserve: (day, user, plan) => it.reserve(day, user, plan, RESERVED, limits), it };
}

test("a user has a number of questions a day, which start again the next day", () => {
  const { ask } = quota();
  assert.deepEqual([1, 2, 3, 4].map(() => ask("2026-12-25")), [null, null, null, "daily_limit"]);
  assert.equal(ask("2026-12-25", { user: "b" }), null);
  assert.equal(ask("2026-12-26"), null);
});

test("long questions reach the tokens of the day before the number of questions", () => {
  const { ask } = quota();
  assert.deepEqual([1, 2].map(() => ask("2026-12-25", { tokens: 50 })), [null, "daily_limit"]);
});

test("the tokens of the month outlast the days, also into the next year", () => {
  const { ask } = quota();
  assert.deepEqual(["01", "02", "03", "04"].map((day) => ask(`2026-12-${day}`, { tokens: 40 })), [null, null, null, "monthly_limit"]);
  assert.equal(ask("2026-12-31", { user: "b" }), null);
  assert.equal(ask("2026-12-31"), "monthly_limit");
  assert.equal(ask("2027-01-01"), null);
});

test("free questions don't take the tokens of subscribers", () => {
  const { reserve, ask } = quota({ free: 250, subscriber: 250 });
  assert.deepEqual(["a", "b", "c"].map((user) => reserve("2026-12-25", user, "free")), [null, null, "busy"]);
  assert.equal(ask("2026-12-25", { user: "d", plan: "subscriber" }), null);
});

test("a question without an answer is given back, and too many about something else pause", () => {
  const { ask } = quota();
  for (let i = 0; i < 4; i++) assert.equal(ask("2026-12-25", { tokens: 0, outcome: "failed" }), null);
  assert.deepEqual([1, 2, 3].map(() => ask("2026-12-25", { tokens: 1, outcome: "off_topic" })), [null, null, "paused"]);
  assert.equal(ask("2026-12-26"), null);
});

test("only this day and this month are kept", () => {
  const { ask, it } = quota();
  for (const day of ["2026-11-30", "2026-12-01", "2026-12-02"]) ask(day);
  assert.deepEqual(it.sql.exec("SELECT DISTINCT day FROM used ORDER BY day").toArray().map((row) => row.day), ["2026-12", "2026-12-02"]);
});

test("every plan has all limits, as a missing one would be no limit", () => {
  for (const app of Object.values(APPS)) {
    for (const plan of Object.values(app.plans)) {
      for (const limit of ["questionsPerDay", "tokensPerDay", "tokensPerMonth"]) assert.ok(plan[limit] > 0, limit);
    }
  }
});
