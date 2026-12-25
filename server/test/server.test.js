import assert from "node:assert/strict";
import { test } from "node:test";
import { openAiRequest, parseRequest } from "../src/request.js";
import { getForecast } from "../src/forecast.js";
import { relay } from "../src/relay.js";

const asked = {
  app: "weather",
  installId: "123e4567-e89b-12d3-a456-426614174000",
  language: "sq",
  context: "Tirana, Sat 09:00 12°C clear",
  question: "Can I hike on Saturday?",
  history: [{ question: "And Friday?", answer: "Rain." }],
  source: "gfs_seamless",
};

const stream = (parts) =>
  ReadableStream.from(parts.map((part) => (typeof part === "string" ? new TextEncoder().encode(part) : part)));

async function lines(parts, options = {}) {
  const { answer, finished } = relay(stream(parts), { onEnd: () => {}, ...options });
  const text = await new Response(answer).text();
  await finished;
  return text.trim().split("\n").map((line) => JSON.parse(line));
}

const event = (value) => `event: ${value.type}\ndata: ${JSON.stringify(value)}\n\n`;

test("only a complete request of the app is accepted", () => {
  assert.deepEqual(parseRequest(JSON.stringify({ ...asked, model: "expensive" })), asked);
  const broken = [
    { app: "other" }, { app: "toString" }, { language: "xx" }, { language: "Albanian" }, { installId: "me" }, { question: " " },
    { question: "a".repeat(501) }, { history: Array(4).fill(asked.history[0]) }, { history: [null] }, { source: "cheapest" },
  ];
  for (const change of broken) assert.equal(parseRequest(JSON.stringify({ ...asked, ...change })), null);
  assert.equal(parseRequest(JSON.stringify({ ...asked, source: undefined })).source, undefined);
  for (const body of ["", "null", "[]", "{"]) assert.equal(parseRequest(body), null);
});

test("the question comes last, after the earlier ones", () => {
  const { input, instructions } = openAiRequest(asked, "model", "user");
  assert.deepEqual(input.map((m) => m.role), ["user", "assistant", "user"]);
  assert.equal(input.at(-1).content, asked.question);
  assert.match(instructions, /outdoor[^]*Albanian[^]*Tirana, Sat 09:00/);
});

test("the answer is passed on, also when a character is split between chunks", async () => {
  const bytes = new TextEncoder().encode(
    event({ type: "response.output_text.delta", delta: "Po, është " }) +
    event({ type: "response.output_text.delta", delta: "mirë" }) +
    event({ type: "response.completed", response: { status: "completed", usage: { total_tokens: 42 } } }),
  );
  let tokens;
  const answer = await lines([...bytes].map((byte) => Uint8Array.of(byte)), { onEnd: (used) => (tokens = used) });
  assert.deepEqual(answer, [{ text: "Po, është " }, { text: "mirë" }, { done: true }]);
  assert.equal(tokens, 42);
});

test("an answer that stops early is an error", async () => {
  const part = event({ type: "response.output_text.delta", delta: "Yes" });
  assert.deepEqual(await lines([part]), [{ text: "Yes" }, { error: "failed" }]);
  assert.deepEqual(await lines([event({ type: "error", message: "secret" })]), [{ error: "failed" }]);
});

const lookup = (id) => event({
  type: "response.completed",
  response: {
    id, status: "completed", usage: { total_tokens: 10 },
    output: [{ type: "function_call", call_id: "c1", name: "get_forecast", arguments: '{"names":["Korab"]}' }],
  },
});
const tool = (run) => ({ definition: { name: "get_forecast" }, run });

test("a looked up forecast goes back to the model, which then answers", async () => {
  const asks = [];
  let tokens;
  const answer = await lines([lookup("r1")], {
    tools: [tool(async ({ names }) => ({ text: `${names[0]}: -8°C`, data: { place: names[0] } }))],
    askAgain: async (...ask) => {
      asks.push(ask);
      return stream([
        event({ type: "response.output_text.delta", delta: "Cold" }),
        event({ type: "response.completed", response: { status: "completed", usage: { total_tokens: 5 } } }),
      ]);
    },
    onEnd: (used) => (tokens = used),
  });
  assert.deepEqual(asks, [["r1", [{ type: "function_call_output", call_id: "c1", output: "Korab: -8°C" }], false]]);
  assert.deepEqual(answer, [{ data: { place: "Korab" } }, { text: "Cold" }, { done: true }]);
  assert.equal(tokens, 15);
});

test("a failed lookup is told to the model, and lookups have an end", async () => {
  const asks = [];
  const answer = await lines([lookup("r1")], {
    tools: [tool(async () => { throw new Error("offline"); })],
    askAgain: async (...ask) => (asks.push(ask), stream([lookup("r2")])),
  });
  assert.match(asks[0][1][0].output, /^Error/);
  assert.deepEqual(asks.map((ask) => ask[2]), [false, true]);
  assert.deepEqual(answer, [{ error: "failed" }]);
});

const today = new Date("2026-12-25T10:00:00Z");
const korab = { name: "Mount Korab", country: "North Macedonia", country_code: "MK", feature_code: "PK", elevation: 2764, latitude: 41.79, longitude: 20.55 };
const forecast = {
  utc_offset_seconds: 3600,
  daily: { time: ["2026-12-27"], sunrise: ["2026-12-27T07:03"], sunset: ["2026-12-27T16:10"] },
  hourly: {
    time: ["2026-12-27T09:00", "2026-12-27T10:00"], temperature_2m: [-8.5, -8], apparent_temperature: [-12.8, -12],
    precipitation_probability: [0, 0], precipitation: [0, 0], snowfall: [0, 0], snow_depth: [0.4, 0.4],
    wind_speed_10m: [6.4, 6], wind_gusts_10m: [23, 20], weather_code: [0, 73],
    visibility: [24000, 160],
  },
};

test("a mountain is found across the border, and its forecast is for its height", async () => {
  const loads = [];
  const load = async (url, parameters) => {
    loads.push(parameters);
    return url.includes("geocoding") ? { results: parameters.name === "Mount Korab" ? [korab] : undefined } : forecast;
  };
  const { text, data } = await getForecast({ names: ["Korabbi", "Mount Korab"], is_mountain: true, country: "AL", first_day: "2026-12-27", days: 1 }, load, today);
  assert.equal(loads.at(-1).elevation, 2764);
  assert.match(text, /Mount Korab, North Macedonia, at 2764 m/);
  assert.equal(loads.at(-1).models, "ecmwf_ifs");
  assert.match(text, /Sun 09:00: clear, -8°C, feels like -13°C, wind 6 m\/s.*visibility 24 km.*snow on the ground about 40 cm/);
  assert.doesNotMatch(text, /10:00/);
  assert.deepEqual([data.place, data.elevation, data.days[0].sunset], ["Mount Korab", 2764, "16:10"]);
  assert.deepEqual(data.days[0].hours, [
    { time: "09:00", condition: "Clear", icon: "01d", temperature: -8.5, wind: 6.4, visibility: 24000 },
    { time: "10:00", condition: "Snow", icon: "13d", temperature: -8, wind: 6, visibility: 160 },
  ]);
});

test("the weather model of the app is used, and what it doesn't have is told", async () => {
  const loads = [];
  const without = { ...forecast.hourly, snow_depth: [null, null], visibility: [120, null] };
  const load = async (url, parameters) => (loads.push(parameters), url.includes("geocoding") ? { results: [korab] } : { ...forecast, hourly: without });
  const ask = { names: ["Korab"], is_mountain: true, country: "MK", first_day: "2026-12-27", days: 1, model: "ukmo_seamless" };
  const { text } = await getForecast(ask, load, today);
  assert.equal(loads.at(-1).models, "ukmo_seamless");
  assert.match(text, /Snow on the ground is unknown[^]*visibility 0.1 km/);
  const nothing = { ...forecast, hourly: { ...forecast.hourly, temperature_2m: [null, null] } };
  const beyond = await getForecast(ask, async (url) => (url.includes("geocoding") ? { results: [korab] } : nothing), today);
  assert.match(beyond.text, /^Error/);
  assert.equal(beyond.data, undefined);
});

test("a peak wins over a village with its name", async () => {
  const village = { ...korab, name: "Tomori", feature_code: "PPL", country_code: "AL", elevation: 570 };
  const peak = { ...korab, name: "Tomorr", country_code: "AL", elevation: 2416 };
  const load = async (url) => (url.includes("geocoding") ? { results: [village, peak] } : forecast);
  const ask = { names: ["Tomorr"], country: "AL", first_day: "2026-12-27", days: 1 };
  assert.match((await getForecast({ ...ask, is_mountain: true }, load, today)).text, /at 2416 m/);
  assert.match((await getForecast({ ...ask, is_mountain: false }, load, today)).text, /at 570 m/);
});

test("a summit on the border wins over the range in the country, but not one far away", async () => {
  const range = { ...korab, name: "Korab", country: "Albania", country_code: "AL", feature_code: "MTS", elevation: 2181, latitude: 41.75 };
  const far = { ...korab, name: "Mount Korab", country_code: "US", latitude: 45, longitude: -110 };
  const ask = { names: ["Korab"], is_mountain: true, country: "AL", first_day: "2026-12-27", days: 1 };
  const load = (...results) => async (url) => (url.includes("geocoding") ? { results } : forecast);
  assert.match((await getForecast(ask, load(range, korab), today)).text, /at 2764 m/);
  assert.match((await getForecast(ask, load(range, far), today)).text, /at 2181 m/);
});

test("an airport is no match, and an unknown other name is shown with the asked one", async () => {
  const airport = { ...korab, name: "Tomorr Heliport", feature_code: "AIRH", country_code: "AL" };
  const peak = { ...korab, name: "Varr i Abas Aliut", country_code: "AL", elevation: 2416 };
  const load = async (url) => (url.includes("geocoding") ? { results: [airport, peak] } : forecast);
  const ask = { names: ["Tomorr"], is_mountain: false, country: "AL", first_day: "2026-12-27", days: 1 };
  assert.equal((await getForecast(ask, load, today)).data.place, "Tomorr (Varr i Abas Aliut)");
});

test("hours that are over are not shown", async () => {
  const load = async (url) => (url.includes("geocoding") ? { results: [korab] } : forecast);
  const ask = { names: ["Mount Korab"], is_mountain: true, country: null, first_day: "2026-12-27", days: 1 };
  const { data } = await getForecast(ask, load, new Date("2026-12-27T09:30:00Z"));
  assert.deepEqual(data.days[0].hours.map((hour) => hour.time), ["10:00"]);
});

test("without a place or a coming day there is no forecast", async () => {
  const town = { ...korab, name: "Korab", feature_code: "PPL", country_code: "PL" };
  const load = async () => ({ results: [town] });
  const ask = { names: ["Korab"], is_mountain: false, country: "AL", first_day: "2026-12-27", days: 1 };
  assert.match((await getForecast(ask, load, today)).text, /^Error: none/);
  assert.match((await getForecast({ ...ask, first_day: "2027-02-01" }, load, today)).text, /^Error: there is no forecast/);
  assert.match((await getForecast({ ...ask, first_day: "Sunday" }, load, today)).text, /^Error: first_day/);
});
