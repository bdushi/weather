import { APPS } from "./apps.js";
import { MAX_BODY_BYTES, nextRequest, openAiRequest, parseRequest } from "./request.js";
import { relay } from "./relay.js";

export { Quota } from "./quota.js";

/** More than the largest accepted request, its lookups and its answer can cost. */
const RESERVED_TOKENS = 45_000;

const refuse = (error, status) => Response.json({ error }, { status });

/** Answers `POST /ask` for the apps in `apps.js`, so that the key of OpenAI stays out of them. */
export default {
  async fetch(request, env, ctx) {
    if (request.method !== "POST" || new URL(request.url).pathname !== "/ask") return refuse("not_found", 404);
    if (Number(request.headers.get("content-length") ?? Infinity) > MAX_BODY_BYTES) return refuse("invalid", 413);
    const asked = parseRequest(await request.text());
    if (!asked) return refuse("invalid", 400);

    const day = new Date().toISOString().slice(0, 10);
    const user = await sha256(`${asked.app}:${asked.installId}`);
    const quota = env.QUOTA.getByName("all");
    const refused = await quota.reserve(day, user, RESERVED_TOKENS, APPS[asked.app].questionsPerDay);
    if (refused) return refuse(refused, 429);

    const first = openAiRequest(asked, env.MODEL, user);
    let events;
    try {
      events = await askOpenAi(env, first);
    } catch {
      await quota.settle(day, user, RESERVED_TOKENS, 0, false);
      return refuse("failed", 502);
    }
    const { answer, finished } = relay(events, {
      tools: APPS[asked.app].tools,
      source: asked.source,
      askAgain: (previousId, outputs, isLast) => askOpenAi(env, nextRequest(first, previousId, outputs, isLast)),
      onEnd: (tokens) => ctx.waitUntil(quota.settle(day, user, RESERVED_TOKENS, tokens ?? RESERVED_TOKENS, true)),
    });
    ctx.waitUntil(finished);
    return new Response(answer, { headers: { "content-type": "application/x-ndjson", "cache-control": "no-store" } });
  },
};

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
