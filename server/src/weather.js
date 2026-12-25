import { MODEL_NAMES, loadForecast, loadJson, skyOf } from "./openMeteo.js";

const VALUES = [
  "temperature_2m", "apparent_temperature", "relative_humidity_2m", "pressure_msl", "wind_speed_10m", "wind_direction_10m",
  "wind_gusts_10m", "weather_code", "is_day", "visibility", "precipitation_probability",
].join();
const OPTIONAL = new Set(["wind_gusts_10m", "visibility", "precipitation_probability"]);
const STEP_HOURS = 3;
const MAX_STEPS = 40;

/** Where the weather is asked for: a `city` by its name, or a place by `lat` and `lon`. Null when it is not valid. */
export function parsePlace(body) {
  let json;
  try {
    json = JSON.parse(body);
  } catch {
    return null;
  }
  if (json === null || typeof json !== "object") return null;
  const { city, lat, lon, language, model } = json;
  const within = (value, limit) => typeof value === "number" && Math.abs(value) <= limit;
  const byName = typeof city === "string" && city.trim() !== "" && city.length <= 100;
  const valid =
    (byName || (city === undefined && within(lat, 90) && within(lon, 180))) &&
    typeof language === "string" && /^[a-z]{2,3}$/.test(language) &&
    (model === undefined || MODEL_NAMES.includes(model));
  if (!valid) return null;
  return byName ? { city: city.trim(), language, model } : { lat: rounded(lat), lon: rounded(lon), language, model };
}

/** About a kilometer: enough for the weather, and nobody's address. */
const rounded = (degrees) => Math.round(degrees * 100) / 100;

/** OpenWeather finds the city, as Open-Meteo can't name the one at a place. Null when there is none. */
export async function findCity({ city, lat, lon, language }, key, load = loadJson) {
  const found = await load("https://api.openweathermap.org/data/2.5/weather", {
    ...(city === undefined ? { lat, lon } : { q: city }), lang: language, appid: key,
  });
  return found && { id: found.id, name: found.name, country: found.sys?.country ?? "", lat: found.coord.lat, lon: found.coord.lon };
}

/**
 * The weather now and in the next five days, in steps at the hours of the place that can be divided by three. Times are
 * seconds since 1970. High and low are those of the whole day. Values a model doesn't have are null.
 */
export async function getWeather(city, model, load = loadJson) {
  const forecast = await loadForecast(load, { latitude: rounded(city.lat), longitude: rounded(city.lon) }, model, {
    current: VALUES,
    hourly: VALUES,
    daily: "temperature_2m_max,temperature_2m_min,sunrise,sunset",
    forecast_days: 6,
    timeformat: "unixtime",
  });
  const { current, hourly, daily, utc_offset_seconds: utcOffset } = forecast;
  const dayOf = (time) => Math.max(daily.time.findLastIndex((start) => start <= time), 0);
  const moment = (time, value) => ({
    time,
    sky: skyOf(value("weather_code")),
    isDay: value("is_day") === 1,
    temperature: value("temperature_2m"),
    feelsLike: value("apparent_temperature"),
    high: daily.temperature_2m_max[dayOf(time)] ?? value("temperature_2m"),
    low: daily.temperature_2m_min[dayOf(time)] ?? value("temperature_2m"),
    humidity: Math.round(value("relative_humidity_2m")),
    pressure: Math.round(value("pressure_msl")),
    windSpeed: value("wind_speed_10m"),
    windDirection: Math.round(value("wind_direction_10m")),
    gusts: value("wind_gusts_10m") ?? null,
    visibility: value("visibility") ?? null,
    precipitation: value("precipitation_probability") ?? null,
  });
  const isKnown = (i) => VALUES.split(",").every((name) => OPTIONAL.has(name) || hourly[name][i] != null);
  const isStep = (time) => ((time + utcOffset) / 3600) % STEP_HOURS === 0;
  const today = dayOf(current.time);
  return {
    utcOffset,
    sunrise: daily.sunrise[today],
    sunset: daily.sunset[today],
    now: moment(current.time, (name) => current[name]),
    steps: hourly.time
      .flatMap((time, i) => (time > current.time && isStep(time) && isKnown(i) ? [moment(time, (name) => hourly[name][i])] : []))
      .slice(0, MAX_STEPS),
  };
}
