import { DurableObject } from "cloudflare:workers";

const offTopic = (user) => `off_topic:${user}`;
const tokensOf = (who) => `tokens:${who}`;

/**
 * Counts the questions and tokens of each user of an app, and the tokens of everyone with the same plan, per UTC day,
 * which is when the free tokens of OpenAI start again. The tokens of a user are also counted per month. Each plan has
 * its own tokens, so that free questions can never take those of subscribers. There is one instance, so two questions
 * can't take the same last place.
 *
 * - `reserve`: Takes a question and, for the plan, the most tokens it can cost. Returns null, or why it is refused.
 * - `settle`: Replaces the reserved tokens with the used ones, and counts `userTokens` for the user. A question that was
 *   not `answered` is given back. One that was `off_topic` is given back too, but counted: too many of them pause the user.
 * - `subscription`, `keepSubscription`: What Google last said about one, by the hash of its token.
 */
export class Quota extends DurableObject {
  constructor(ctx, env) {
    super(ctx, env);
    this.sql = ctx.storage.sql;
    this.sql.exec("CREATE TABLE IF NOT EXISTS used (day TEXT, who TEXT, amount INTEGER, PRIMARY KEY (day, who))");
    this.sql.exec("CREATE TABLE IF NOT EXISTS subscriptions (id TEXT PRIMARY KEY, until INTEGER, checked INTEGER)");
  }

  reserve(day, user, plan, tokens, { questionsPerDay, offTopicPerDay, tokensPerDay, tokensPerMonth }) {
    const month = day.slice(0, 7);
    this.sql.exec("DELETE FROM used WHERE day < ? AND day <> ?", day, month);
    if (this.used(day, offTopic(user)) >= offTopicPerDay) return "paused";
    if (this.used(month, tokensOf(user)) >= tokensPerMonth) return "monthly_limit";
    if (this.used(day, user) >= questionsPerDay || this.used(day, tokensOf(user)) >= tokensPerDay) return "daily_limit";
    if (this.used(day, tokensOf(plan)) + tokens > Number(this.env.TOKENS_PER_DAY[plan])) return "busy";
    this.add(day, user, 1);
    this.add(day, tokensOf(plan), tokens);
    return null;
  }

  settle(day, user, plan, { reserved, used, userTokens, outcome }) {
    this.add(day, tokensOf(plan), used - reserved);
    this.add(day, tokensOf(user), userTokens);
    this.add(day.slice(0, 7), tokensOf(user), userTokens);
    if (outcome !== "answered") this.add(day, user, -1);
    if (outcome === "off_topic") this.add(day, offTopic(user), 1);
  }

  subscription(id) {
    return this.sql.exec("SELECT until, checked FROM subscriptions WHERE id = ?", id).toArray()[0] ?? null;
  }

  keepSubscription(id, { until, checked }) {
    this.sql.exec("DELETE FROM subscriptions WHERE until < ? AND checked < ?", checked, checked - 86_400_000);
    this.sql.exec("INSERT OR REPLACE INTO subscriptions VALUES (?, ?, ?)", id, until, checked);
  }

  used(day, who) {
    return this.sql.exec("SELECT amount FROM used WHERE day = ? AND who = ?", day, who).toArray()[0]?.amount ?? 0;
  }

  add(day, who, amount) {
    this.sql.exec(
      "INSERT INTO used VALUES (?, ?, ?) ON CONFLICT (day, who) DO UPDATE SET amount = amount + excluded.amount",
      day, who, amount,
    );
  }
}
