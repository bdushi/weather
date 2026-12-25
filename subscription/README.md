# Subscription

More questions for the assistant, sold through Google Play. Nothing opens by itself: the one sheet opens from the onboarding, from the message that today's questions are used, and from the settings.

| Module | What it does |
|---|---|
| `:subscription:domain` | What a subscription is, and what can be done with it |
| `:subscription:data` | Asks Google Play, and tells the server about a purchase |
| `:subscription:presentation` | The sheet, and the small pieces that open it |

There is no account in the app. Google Play knows what its user bought, also on another phone. The app sends that purchase along with each question, and the server asks Google whether it is paid. The app never decides that itself.

`:assistant` knows nothing about this. It only has an `AssistantPass`, which the app connects to the subscription in `SubscriptionConfigModule`.

## Where it is sold

`shop` in `gradle.properties`:

- `NONE`: nothing is sold, and no place mentions it.
- `TEST`: a debug build that pretends to sell, without money. `./gradlew :app:assembleDebug -Pshop=TEST`. The live server gives nothing for it. In a release build this is the same as `NONE`.
- `GOOGLE_PLAY`: the real one.

## Before turning it on

1. The app in the Google Play Console, with a payments profile.
2. There, a subscription with the id `assistant`, and two base plans that renew by themselves: monthly and yearly. The app shows Google's prices.
3. In Google Cloud, a project with the Google Play Android Developer API and a service account with a JSON key. Invite its email address in the Play Console, with the right to see financial data and manage orders and subscriptions.
4. In `server/`: `npx wrangler secret put GOOGLE_SERVICE_ACCOUNT < key.json`, then delete the file.
5. The paid plan of Open-Meteo, as an app with a subscription is commercial. A privacy policy that mentions Google Play.
6. A purchase with a license tester of the Play Console, which costs nothing.
7. `shop=GOOGLE_PLAY`. Debug builds have another package name, so Google Play sells nothing in them.
