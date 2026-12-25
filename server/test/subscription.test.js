import assert from "node:assert/strict";
import { generateKeyPairSync, verify } from "node:crypto";
import { readFile } from "node:fs/promises";
import { test } from "node:test";
import { APPS } from "../src/apps.js";
import { googlePlay, isPaid, isToken } from "../src/subscription.js";

const keys = generateKeyPairSync("rsa", { modulusLength: 2048 });
const account = {
  client_email: "server@example.com",
  private_key: keys.privateKey.export({ type: "pkcs8", format: "pem" }),
  token_uri: "https://google.example/token",
};
const token = "a-purchase-token-of-google-play";

function store(purchase, status = 200) {
  const calls = [];
  const load = async (address, { method, headers, body }) => {
    calls.push({ address, method, headers, body });
    if (address === account.token_uri) return Response.json({ access_token: "access", expires_in: 3600 });
    return Response.json(purchase, { status });
  };
  return { calls, google: googlePlay(account, APPS.weather.subscription, "https://play.example", load) };
}

const purchase = (state, more) => ({
  subscriptionState: `SUBSCRIPTION_STATE_${state}`,
  acknowledgementState: "ACKNOWLEDGEMENT_STATE_ACKNOWLEDGED",
  lineItems: [{ productId: "assistant", expiryTime: "2027-01-25T10:00:00Z" }],
  ...more,
});
const until = Date.parse("2027-01-25T10:00:00Z");

test("the server signs in to Google with its own key, and asks for the purchase", async () => {
  const { google, calls } = store(purchase("ACTIVE"));
  assert.equal(await google.paidUntil(token), until);
  const [header, claims, signature] = calls[0].body.get("assertion").split(".");
  assert.ok(verify("sha256", Buffer.from(`${header}.${claims}`), keys.publicKey, Buffer.from(signature, "base64url")));
  assert.equal(JSON.parse(Buffer.from(claims, "base64url")).iss, account.client_email);
  assert.equal(calls[1].headers.authorization, "Bearer access");
  assert.equal(calls[1].address, `https://play.example/androidpublisher/v3/applications/al.bruno.weather/purchases/subscriptionsv2/tokens/${token}`);
  assert.equal(calls.length, 2);
});

test("only a paid subscription of this app counts", async () => {
  const paid = async (...answer) => (await store(...answer).google.paidUntil(token)) > 0;
  for (const state of ["ACTIVE", "IN_GRACE_PERIOD", "CANCELED"]) assert.ok(await paid(purchase(state)), state);
  for (const state of ["ON_HOLD", "PAUSED", "PENDING", "EXPIRED"]) assert.ok(!(await paid(purchase(state))), state);
  assert.ok(!(await paid(purchase("ACTIVE", { lineItems: [{ productId: "other", expiryTime: "2027-01-25T10:00:00Z" }] }))));
  assert.ok(!(await paid({}, 404)));
  await assert.rejects(paid({}, 500));
});

test("a new purchase is confirmed, as Google gives the money back otherwise", async () => {
  const { google, calls } = store(purchase("ACTIVE", { acknowledgementState: "ACKNOWLEDGEMENT_STATE_PENDING" }));
  await google.paidUntil(token);
  assert.equal(calls.at(-1).method, "POST");
  assert.ok(calls.at(-1).address.endsWith(`/purchases/subscriptions/assistant/tokens/${token}:acknowledge`));
});

test("Google is asked now and then, and a paid subscription outlasts its outage", async () => {
  const hour = 3_600_000;
  let asked = 0;
  let kept = null;
  const works = { paidUntil: async () => (asked++, 100 * hour) };
  const fails = { paidUntil: async () => { throw new Error("offline"); } };
  const check = (google, now, isNew) => isPaid(token, google, { known: kept, keep: (it) => (kept = it), now, isNew });

  assert.ok(await check(works, 0));
  assert.ok(await check(works, 5 * hour));
  assert.equal(asked, 1);
  await check(works, 5 * hour, true);
  await check(works, 12 * hour);
  assert.equal(asked, 3);
  assert.ok(await check(fails, 50 * hour));
  await assert.rejects(check(fails, 101 * hour));
  assert.equal(await check({ paidUntil: async () => 0 }, 101 * hour), false);
  assert.equal(await check(fails, 101 * hour + 1), false);
});

test("a token can't change the address it is put into", () => {
  assert.ok(isToken(`${token}.AO-J1Oz_9`));
  for (const it of ["short", `${token}/../x`, `${token}?a=b`, `${token}%2F`, 5, null, undefined]) assert.ok(!isToken(it), String(it));
});

test("the numbers of questions in the app are the ones of the server", async () => {
  const kotlin = await readFile(new URL("../../subscription/domain/src/main/java/al/bruno/subscription/domain/model/Questions.kt", import.meta.url), "utf8");
  const { free, subscriber } = APPS.weather.plans;
  assert.match(kotlin, new RegExp(`FREE_QUESTIONS_A_DAY = ${free.questionsPerDay}\\b`));
  assert.match(kotlin, new RegExp(`SUBSCRIBER_QUESTIONS_A_DAY = ${subscriber.questionsPerDay}\\b`));
});
