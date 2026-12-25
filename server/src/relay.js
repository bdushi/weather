import { isOffTopic } from "./offTopic.js";

/** How often the model may look something up before it has to answer. */
export const MAX_LOOKUPS = 2;
const MAX_CALLS = 3;

/**
 * Turns the event streams of OpenAI into one JSON object per line for the app: `{"text"}` for each piece of
 * the answer, `{"data"}` for what was looked up, then `{"done":true}`, or `{"error"}` when the answer is not complete.
 *
 * When the model wants to look something up, runs the `tools`, in the `source` the app chose, and passes the results to `askAgain`, which
 * returns the next event stream. `onEnd` gets the tokens used, or null when OpenAI didn't tell, and whether the question
 * was about something else. Then the app gets `{"error":"off_topic"}`.
 */
export function relay(events, { tools = [], source, askAgain, onEnd }) {
  const { readable, writable } = new TransformStream();
  const writer = writable.getWriter();
  const encoder = new TextEncoder();
  const send = (line) => writer.write(encoder.encode(JSON.stringify(line) + "\n"));

  const run = async () => {
    let tokens = 0;
    let result = { error: "failed" };
    try {
      for (let lookups = 0; ; lookups++) {
        const response = await readResponse(events, (text) => send({ text }));
        tokens = tokens === null || !response?.usage ? null : tokens + response.usage.total_tokens;
        if (response?.status !== "completed") break;
        const calls = response.output?.filter((item) => item.type === "function_call") ?? [];
        if (calls.length === 0) {
          result = { done: true };
          break;
        }
        if (isOffTopic(calls)) {
          result = { error: "off_topic" };
          break;
        }
        if (lookups === MAX_LOOKUPS) break;
        const found = await Promise.all(calls.map((call, index) => lookUp(call, index, tools, source)));
        for (const { data } of found) if (data) await send({ data });
        const outputs = found.map(({ text }, index) => ({
          type: "function_call_output", call_id: calls[index].call_id, output: text,
        }));
        events = await askAgain(response.id, outputs, lookups + 1 === MAX_LOOKUPS);
      }
    } catch (error) {
      console.error("The answer stopped early", error?.name);
      tokens = null;
    }
    onEnd(tokens, result.error === "off_topic");
    await send(result).then(() => writer.close()).catch(() => {});
  };
  return { answer: readable, finished: run() };
}

async function lookUp(call, index, tools, source) {
  try {
    const tool = tools.find((it) => it.definition.name === call.name);
    if (index >= MAX_CALLS || !tool) return { text: "Error: not available." };
    return await tool.run(JSON.parse(call.arguments), source);
  } catch {
    return { text: "Error: the lookup failed. There is no forecast for this place now." };
  }
}

/** Returns the finished response, or null when the stream ends without one. */
async function readResponse(events, onText) {
  const decoder = new TextDecoder();
  let buffer = "";
  let response = null;

  const handle = async (line) => {
    if (!line.startsWith("data:")) return;
    let event;
    try {
      event = JSON.parse(line.slice(5));
    } catch {
      return;
    }
    switch (event.type) {
      case "response.output_text.delta":
      case "response.refusal.delta":
        return onText(event.delta);
      case "response.completed":
      case "response.incomplete":
      case "response.failed":
        response = event.response;
    }
  };

  for await (const chunk of events) {
    buffer += decoder.decode(chunk, { stream: true });
    const lines = buffer.split(/\r?\n/);
    buffer = lines.pop();
    for (const line of lines) await handle(line);
  }
  await handle(buffer);
  return response;
}
