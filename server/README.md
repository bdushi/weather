# Assistant server

A small Cloudflare Worker between the `:assistant:data` module and OpenAI. It keeps the OpenAI key out of the apps, holds the instructions of each app, and limits how much can be asked.

For the weather app the model can look up the forecast of any place, for its height. `src/forecast.js` gets it from [Open-Meteo](https://open-meteo.com), which is free for non-commercial use. The app chooses the weather model, so that the assistant and its weather screen agree.

One server serves all apps. To add one, add it to `src/apps.js`.

## Set it up

1. Create a free account at [Cloudflare](https://dash.cloudflare.com/sign-up).
2. In the OpenAI project used here, turn on data sharing, so that the free daily tokens apply. The app tells its users about this before the first question.
3. In this folder:

```sh
npm install
npx wrangler login
npx wrangler deploy
npx wrangler secret put OPENAI_API_KEY
```

4. Put the address that `deploy` prints into `assistantUrl` in the project's `gradle.properties`. Without it the apps don't show the assistant.

## Limits

| Limit | Where |
|---|---|
| Questions a day for each installation | `questionsPerDay` in `src/apps.js` |
| Tokens a day for everyone | `TOKENS_PER_DAY` in `wrangler.jsonc` |

Someone can get more questions by installing the app again, so the limit for everyone is the one that protects the bill. Keep it below the free tokens of your OpenAI account, and set a budget there too: anything above the free tokens is billed.

## Try it on this computer

Put `OPENAI_API_KEY=...` into `.dev.vars`, which is not in Git, and run `npm run dev`. `npm test` runs the tests, without OpenAI.
