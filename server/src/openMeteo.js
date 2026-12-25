/** The weather models an app can choose from, with their names at Open-Meteo. The first is used when it chooses none. */
const MODELS = { ecmwf: "ecmwf_ifs", gfs: "gfs_seamless", icon: "icon_seamless", met_office: "ukmo_seamless" };
export const MODEL_NAMES = Object.keys(MODELS);

/**
 * The sky for each WMO code, up to and including the number. The apps know these names, so a new one needs a new
 * version of the address.
 */
const SKIES = [
  [0, "clear"], [1, "mostly_clear"], [2, "partly_cloudy"], [3, "overcast"], [48, "fog"], [57, "drizzle"], [67, "rain"],
  [77, "snow"], [82, "rain_showers"], [86, "snow_showers"], [99, "thunderstorm"],
];

export const skyOf = (code) => (SKIES.find(([last]) => code <= last) ?? SKIES.at(-1))[1];

/** All values come from one model, so that they fit together. `options` are more parameters of Open-Meteo. */
export const loadForecast = (load, { latitude, longitude }, model = MODEL_NAMES[0], options) =>
  load("https://api.open-meteo.com/v1/forecast", {
    latitude, longitude, models: MODELS[model], wind_speed_unit: "ms", timezone: "auto", ...options,
  });

/** Answers 404 with null. The parameters can have a place or a key, so they are never logged. */
export async function loadJson(address, parameters) {
  const url = new URL(address);
  for (const [name, value] of Object.entries(parameters)) url.searchParams.set(name, value);
  const response = await fetch(url, { signal: AbortSignal.timeout(6_000) });
  if (response.status === 404) return null;
  if (!response.ok) {
    console.error(`${url.host} refused the request`, response.status);
    throw new Error(url.host);
  }
  return response.json();
}
