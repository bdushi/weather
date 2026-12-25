const SECONDS = 600;

/**
 * Keeps forecasts of Open-Meteo for ten minutes, as all users share its daily limit. OpenWeather is not kept: its
 * address has the key.
 */
export const cached = (load, cache, waitUntil) => async (address, parameters) => {
  if (address !== "https://api.open-meteo.com/v1/forecast") return load(address, parameters);
  const key = `${address}?${new URLSearchParams(parameters)}`;
  const kept = await cache.match(key);
  if (kept) return kept.json();
  const value = await load(address, parameters);
  waitUntil(cache.put(key, Response.json(value, { headers: { "cache-control": `max-age=${SECONDS}` } })));
  return value;
};
