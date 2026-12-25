# Server

A small Cloudflare Worker between the app and the services it uses. It keeps their keys out of the app, and holds the lists they need, such as the weather models and the names of the skies.

| Address | Answers with | Uses |
|---|---|---|
| `POST /v1/city` | The name and place of a city | OpenWeather |
| `POST /v1/weather` | The city, its weather now and the next five days | OpenWeather, [Open-Meteo](https://open-meteo.com) |
| `POST /v1/ask` | The answer of the assistant, in pieces | OpenAI, Open-Meteo |
| `POST /v1/subscription` | Whether a new subscription is paid. Confirms it to Google | Google Play |

Only the city suggestions while typing go from the app to Open-Meteo directly.

All values come from the one weather model the app chooses, so that the assistant and the weather screen agree. The names of the models and skies are in `src/openMeteo.js`. The app has the same ones in `WeatherModel.kt` and `Sky.kt`, and `npm test` compares them.

Installed apps can't be changed, so an address must keep its answer. For a different one, add `/v2/`.

For the assistant, one server can serve several apps. To add one, add it to `src/apps.js`. For the weather app the model can look up the forecast of any place, for its height.

## Set it up

1. Create a free account at [Cloudflare](https://dash.cloudflare.com/sign-up).
2. In the OpenAI project used here, turn on data sharing, so that the free daily tokens apply. The app tells its users about this before the first question.
3. In this folder:

```sh
npm install
npx wrangler login
npx wrangler deploy
npx wrangler secret put OPENAI_API_KEY
npx wrangler secret put OPENWEATHER_API_KEY
```

4. Put the address that `deploy` prints into `serverUrl` in the project's `gradle.properties`.

## Limits

| Limit | Where |
|---|---|
| Requests a minute for each internet address | `ratelimits` in `wrangler.jsonc` |
| Questions a day, and tokens a day and a month, for each user | `plans` in `src/apps.js` |
| Questions about something else a day, before the assistant is paused until tomorrow | `offTopicPerDay` in `src/apps.js` |
| Tokens a day for everyone with the same plan | `TOKENS_PER_DAY` in `wrangler.jsonc` |

The model decides what is about something else, by the instructions of the app. Such a question is not taken from the daily ones.

Someone can get more questions by installing the app again, so the limit for everyone is the one that protects the bill. Keep `free` below the free tokens of your OpenAI account, and set a budget there too: anything above the free tokens is billed. Subscribers have their own tokens, so nobody can use them up with free questions.

The limits of a subscriber belong to the subscription, not to the phone. The server asks Google Play about it at most every six hours, and at once after a purchase. Without the secret `GOOGLE_SERVICE_ACCOUNT` everyone has the free limits. See [`subscription/README.md`](../subscription/README.md).

On 25 December 2026 ten usual questions took 4,700 tokens on average, and 7,400 at most.

Open-Meteo is free for non-commercial use, up to about 10,000 requests a day. All users share them, so forecasts are kept for ten minutes.

## Try it on this computer

Put `OPENAI_API_KEY=...` and `OPENWEATHER_API_KEY=...` into `.dev.vars`, which is not in Git, and run `npm run dev`. `npm test` runs the tests, without any of the services.
