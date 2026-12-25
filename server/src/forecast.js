const SUMMITS = new Set(["PK", "MT", "HLL", "PASS", "VLC"]);
const RANGES = new Set(["PKS", "MTS", "HLLS", "RDGE"]);
const NOT_A_DESTINATION = /^(AIR|RSTN|BUST|HTL|SCH|HSP)/;
const BORDER_KM = 30;
const MAX_NAMES = 5;
const MAX_DAYS = 3;
const LAST_DAY = 15;
const DAY_MS = 86_400_000;
/** The weather models an app can choose from, by their names at Open-Meteo. The first is used when it chooses none. */
export const MODELS = ["ecmwf_ifs", "gfs_seamless", "icon_seamless", "ukmo_seamless"];
const HOURLY = [
  "temperature_2m", "apparent_temperature", "precipitation_probability", "precipitation", "snowfall", "snow_depth",
  "wind_speed_10m", "wind_gusts_10m", "weather_code", "visibility",
];

/**
 * What the model can look up. Its result has `text` for the model, also when something went wrong, so that it can tell
 * the user. The model does not choose the source: that is `source`, which comes from the app. With a forecast it also has `data`, which the app shows hour by hour.
 */
export const forecastTool = {
  definition: {
    type: "function",
    name: "get_forecast",
    description: `Finds a town, mountain or other place and returns its forecast, for its height, at most ${LAST_DAY} days ahead.`,
    strict: true,
    parameters: {
      type: "object",
      properties: {
        names: {
          type: "array",
          items: { type: "string" },
          description:
            `3 to ${MAX_NAMES} spellings of the place, best first, without region or country: its local name with the local letters, that name with and without its article or ending, and its English name. Correct the spelling. For a mountain also give the name without "Mount" or "Maja". Examples: Valbonë, Valbona, Valbone. Mount Korab, Korab, Korabi.`,
        },
        is_mountain: { type: "boolean", description: "Whether the place is a mountain, a peak or a pass." },
        country: { type: ["string", "null"], description: "Two-letter code of the country, or null when unknown." },
        first_day: { type: "string", description: "YYYY-MM-DD" },
        days: { type: "integer", description: `1 to ${MAX_DAYS}` },
      },
      required: ["names", "is_mountain", "country", "first_day", "days"],
      additionalProperties: false,
    },
  },
  run: (asked, source) => getForecast({ ...asked, model: source }),
};

export async function getForecast({ names, is_mountain, country, first_day, days, model = MODELS[0] }, load = loadJson, today = new Date()) {
  const start = Date.parse(`${first_day}T00:00:00Z`);
  const midnight = Date.parse(`${today.toISOString().slice(0, 10)}T00:00:00Z`);
  if (Number.isNaN(start) || start < midnight - DAY_MS) return { text: "Error: first_day is not a coming day." };
  if (start > midnight + LAST_DAY * DAY_MS) return { text: `Error: there is no forecast more than ${LAST_DAY} days ahead.` };
  const place = await findPlace(names.slice(0, MAX_NAMES), country, is_mountain, load);
  if (!place) return { text: `Error: none of these places was found: ${names.join(", ")}. There is no forecast for them.` };

  const end = Math.min(start + (Math.min(Math.max(days, 1), MAX_DAYS) - 1) * DAY_MS, midnight + LAST_DAY * DAY_MS);
  const forecast = await load("https://api.open-meteo.com/v1/forecast", {
    latitude: place.latitude,
    longitude: place.longitude,
    ...(place.elevation === undefined ? {} : { elevation: place.elevation }),
    models: model,
    hourly: HOURLY.join(),
    daily: "sunrise,sunset",
    wind_speed_unit: "ms",
    timezone: "auto",
    start_date: first_day,
    end_date: new Date(end).toISOString().slice(0, 10),
  });
  if (forecast.hourly.temperature_2m.every((it) => it == null)) return { text: "Error: the chosen weather model does not reach these days yet." };
  return { text: describe(place, forecast), data: hourByHour(place, forecast, today) };
}

/**
 * The first match in the country, by the order of the names. For a mountain a summit is best, then a range, then a
 * village with its name. A summit on a border may be listed in the other country, so one close by counts too.
 */
async function findPlace(names, country, isMountain, load) {
  const found = await Promise.all(names.map((name) =>
    load("https://geocoding-api.open-meteo.com/v1/search", { name, count: 10, language: "en" })));
  const places = found.flatMap(({ results = [] }, i) => results
    .filter((place) => !NOT_A_DESTINATION.test(place.feature_code))
    .map((place) => ({ ...place, name: knownAs(names[i], place.name) })));
  const inCountry = places.filter((place) => !country || place.country_code === country.toUpperCase());
  if (!isMountain) return inCountry[0] ?? null;
  const isSummit = (place) => SUMMITS.has(place.feature_code);
  const isClose = (place) => inCountry.length === 0 || inCountry.some((it) => distanceKm(it, place) < BORDER_KM);
  return inCountry.find(isSummit)
    ?? places.find((place) => isSummit(place) && isClose(place))
    ?? inCountry.find((place) => RANGES.has(place.feature_code))
    ?? inCountry[0] ?? null;
}

/** The map may only know a place by another name. Then both are shown, so that a wrong match is noticed. */
function knownAs(asked, name) {
  const words = (text) => text.normalize("NFD").replace(/\p{M}/gu, "").toLowerCase().split(/[^\p{L}]+/u).filter(Boolean);
  const start = (word) => word.slice(0, 4);
  const known = words(name).map(start);
  return words(asked).some((word) => known.includes(start(word))) ? name : `${asked} (${name})`;
}

function distanceKm(a, b) {
  const north = (a.latitude - b.latitude) * 111;
  const east = (a.longitude - b.longitude) * 111 * Math.cos((a.latitude * Math.PI) / 180);
  return Math.hypot(north, east);
}

function describe(place, { hourly, daily, elevation }) {
  const where = [place.name, place.admin1, place.country].filter(Boolean).join(", ");
  const lines = [`Forecast for ${where}, at ${Math.round(place.elevation ?? elevation)} m, in its local time:`];
  daily.time.forEach((day, i) =>
    lines.push(`${weekday(day)} ${day}: sunrise ${daily.sunrise[i].slice(11)}, sunset ${daily.sunset[i].slice(11)}`));
  if (hourly.snow_depth.every((it) => it == null)) lines.push("Snow on the ground is unknown.");
  hourly.time.forEach((time, i) => {
    const hour = Number(time.slice(11, 13));
    if (hour % 3 !== 0 || hourly.temperature_2m[i] == null) return;
    const value = (key) => hourly[key][i];
    lines.push([
      `${weekday(time.slice(0, 10))} ${time.slice(11)}: ${sky(value("weather_code"))}`,
      `${Math.round(value("temperature_2m"))}°C`,
      `feels like ${Math.round(value("apparent_temperature"))}°C`,
      `wind ${Math.round(value("wind_speed_10m"))} m/s`,
      `gusts ${Math.round(value("wind_gusts_10m"))} m/s`,
      ...(value("visibility") == null ? [] : [`visibility ${kilometers(value("visibility"))} km`]),
      `rain or snow ${value("precipitation_probability") ?? "?"}% ${value("precipitation") ?? "?"} mm`,
      ...(value("snowfall") > 0 ? [`new snow ${value("snowfall")} cm`] : []),
      ...(value("snow_depth") > 0 ? [`snow on the ground about ${Math.round(value("snow_depth") * 100)} cm`] : []),
    ].join(", "));
  });
  return lines.join("\n");
}

/** The coming hours of each day, with the icon names of OpenWeather, which the app has pictures for. */
function hourByHour(place, { hourly, daily, elevation, utc_offset_seconds }, today) {
  const now = new Date(today.getTime() + utc_offset_seconds * 1_000).toISOString().slice(0, 13);
  const days = daily.time.map((date, i) => {
    const sunrise = daily.sunrise[i].slice(11);
    const sunset = daily.sunset[i].slice(11);
    const hours = hourly.time.flatMap((time, at) => {
      if (!time.startsWith(date) || time.slice(0, 13) < now || hourly.temperature_2m[at] == null) return [];
      const clock = time.slice(11);
      const [condition, icon] = picture(hourly.weather_code[at]);
      return [{
        time: clock,
        condition,
        icon: icon + (clock >= sunrise && clock < sunset ? "d" : "n"),
        temperature: hourly.temperature_2m[at],
        wind: hourly.wind_speed_10m[at],
        visibility: hourly.visibility[at],
      }];
    });
    return { date, sunrise, sunset, hours };
  });
  return { place: place.name, elevation: Math.round(place.elevation ?? elevation), days: days.filter((day) => day.hours.length > 0) };
}

const kilometers = (meters) => (meters < 10_000 ? (meters / 1_000).toFixed(1) : Math.round(meters / 1_000));

const weekday = (day) => new Date(`${day}T00:00:00Z`).toLocaleDateString("en", { weekday: "short", timeZone: "UTC" });

/** The same as in `toCondition.kt` of the weather app, so that both show the same sky. */
const SKIES = [
  [0, "clear", "Clear", "01"],
  [1, "mostly clear", "Clear", "02"],
  [2, "partly cloudy", "Clouds", "03"],
  [3, "overcast", "Clouds", "04"],
  [48, "fog", "Fog", "50"],
  [57, "drizzle", "Drizzle", "09"],
  [67, "rain", "Rain", "10"],
  [77, "snow", "Snow", "13"],
  [82, "rain showers", "Rain", "09"],
  [86, "snow showers", "Snow", "13"],
  [99, "thunderstorm", "Thunderstorm", "11"],
];

const skyOf = (code) => SKIES.find(([last]) => code <= last) ?? SKIES.at(-1);
const sky = (code) => skyOf(code)[1];
const picture = (code) => skyOf(code).slice(2);

async function loadJson(address, parameters) {
  const url = new URL(address);
  for (const [name, value] of Object.entries(parameters)) url.searchParams.set(name, value);
  const response = await fetch(url, { signal: AbortSignal.timeout(6_000) });
  if (!response.ok) {
    console.error("Open-Meteo refused the request", response.status);
    throw new Error("Open-Meteo");
  }
  return response.json();
}
