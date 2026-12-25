import { APPS } from "./apps.js";
import { MAX_BODY_BYTES, nextRequest, openAiRequest, parseRequest } from "./request.js";
import { relay } from "./relay.js";
import { cached } from "./cache.js";
import { loadJson } from "./openMeteo.js";
import { googlePlay, isPaid, isToken } from "./subscription.js";
import { findCity, getWeather, parsePlace } from "./weather.js";

export { Quota } from "./quota.js";

/** More than the largest accepted request, its lookups and its answer can cost. */
const RESERVED_TOKENS = 45_000;

/** Counted for the user when OpenAI didn't tell. More than a usual question, but one bad connection doesn't end the day. */
const UNKNOWN_TOKENS = 10_000;

const refuse = (error, status) => Response.json({ error }, { status });

/**
 * The backend of the apps, so that the keys of OpenAI and OpenWeather stay out of them. Everything is a POST, as an
 * address with a place in it could end up in a log.
 *
 * - `/v1/city`: The name of a city, or 404.
 * - `/v1/weather`: The city with its weather.
 * - `/v1/ask`: The answer of the assistant, for the apps in `apps.js`.
 * - `/v1/subscription`: Whether a new subscription is paid.
 */
export default {
  async fetch(request, env, ctx) {
    const route = ROUTES[new URL(request.url).pathname];
    if (request.method !== "POST" || !route) return refuse("not_found", 404);
    if (Number(request.headers.get("content-length") ?? Infinity) > MAX_BODY_BYTES) return refuse("invalid", 413);
    const { success } = await env.REQUESTS.limit({ key: request.headers.get("cf-connecting-ip") ?? "" });
    if (!success) return refuse("too_many", 429);
    return route(await request.text(), env, ctx);
  },
};

const ROUTES = {
  "/v1/city": async (body, env) => {
    const place = parsePlace(body);
    if (!place) return refuse("invalid", 400);
    return answer(async () => {
      const city = await findCity(place, env.OPENWEATHER_API_KEY);
      return city && { city };
    });
  },
  "/v1/weather": async (body, env, ctx) => {
    const place = parsePlace(body);
    if (!place) return refuse("invalid", 400);
    return answer(async () => {
      const city = await findCity(place, env.OPENWEATHER_API_KEY);
      return city && { city, ...(await getWeather(city, place.model, cached(loadJson, caches.default, (it) => ctx.waitUntil(it)))) };
    });
  },
  "/v1/ask": ask,
  "/v1/subscription": async (body, env) => {
    const { app, token } = parsed(body);
    if (!env.GOOGLE_SERVICE_ACCOUNT) return refuse("not_found", 404);
    if (typeof app !== "string" || !Object.hasOwn(APPS, app) || !isToken(token)) return refuse("invalid", 400);
    try {
      return Response.json({ paid: await isSubscriber(app, token, env, { isNew: true }) });
    } catch (error) {
      console.error("The subscription could not be checked", error?.message);
      return refuse("failed", 502);
    }
  },
};

async function answer(load) {
  try {
    const found = await load();
    return found ? Response.json(found, { headers: { "cache-control": "no-store" } }) : refuse("not_found", 404);
  } catch (error) {
    console.error("The weather could not be loaded", error?.name);
    return refuse("failed", 502);
  }
}

function parsed(body) {
  try {
    return JSON.parse(body) ?? {};
  } catch {
    return {};
  }
}

const subscriptionId = (app, token) => sha256(`${app}:subscription:${token}`);

async function isSubscriber(app, token, env, options) {
  if (!env.GOOGLE_SERVICE_ACCOUNT) return false;
  const quota = env.QUOTA.getByName("all");
  const id = await subscriptionId(app, token);
  const google = googlePlay(JSON.parse(env.GOOGLE_SERVICE_ACCOUNT), APPS[app].subscription, env.GOOGLE_PLAY_URL);
  return isPaid(token, google, { ...options, known: await quota.subscription(id), keep: (it) => quota.keepSubscription(id, it) });
}

/** The limits of a subscriber belong to the subscription, so sharing it doesn't give more questions. */
async function ask(body, env, ctx) {
  const asked = parseRequest(body);
  if (!asked) return refuse("invalid", 400);

  const app = APPS[asked.app];
  let isPaying = false;
  try {
    isPaying = asked.subscription !== undefined && await isSubscriber(asked.app, asked.subscription, env);
  } catch (error) {
    console.error("The subscription could not be checked", error?.message);
    return refuse("failed", 502);
  }
  const plan = isPaying ? "subscriber" : "free";
  const day = new Date().toISOString().slice(0, 10);
  const user = await (isPaying ? subscriptionId(asked.app, asked.subscription) : sha256(`${asked.app}:${asked.installId}`));
  const quota = env.QUOTA.getByName("all");
  const refused = await quota.reserve(day, user, plan, RESERVED_TOKENS, { ...app.plans[plan], offTopicPerDay: app.offTopicPerDay });
  if (refused) return refuse(refused, 429);

  const first = openAiRequest(asked, env.MODEL, user);
  let events;
  try {
    events = await askOpenAi(env, first);
  } catch {
    await quota.settle(day, user, plan, { reserved: RESERVED_TOKENS, used: 0, userTokens: 0, outcome: "failed" });
    return refuse("failed", 502);
  }
  const { answer: lines, finished } = relay(events, {
    tools: app.tools,
    source: asked.source,
    askAgain: (previousId, outputs, isLast) => askOpenAi(env, nextRequest(first, previousId, outputs, isLast)),
    onEnd: (tokens, isOffTopic) => ctx.waitUntil(
      quota.settle(day, user, plan, {
        reserved: RESERVED_TOKENS,
        used: tokens ?? RESERVED_TOKENS,
        userTokens: tokens ?? UNKNOWN_TOKENS,
        outcome: isOffTopic ? "off_topic" : "answered",
      }),
    ),
  });
  ctx.waitUntil(finished);
  return new Response(lines, { headers: { "content-type": "application/x-ndjson", "cache-control": "no-store" } });
}

async function askOpenAi(env, body) {
  const response = await fetch(env.OPENAI_URL, {
    method: "POST",
    headers: { "content-type": "application/json", authorization: `Bearer ${env.OPENAI_API_KEY}` },
    body: JSON.stringify(body),
  });
  if (!response.ok) {
    console.error("OpenAI refused the request", response.status);
    throw new Error("OpenAI");
  }
  return response.body;
}

async function sha256(text) {
  const hash = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(text));
  return [...new Uint8Array(hash)].map((byte) => byte.toString(16).padStart(2, "0")).join("");
}
