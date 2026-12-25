import { DurableObject } from "cloudflare:workers";

const offTopic = (user) => `off_topic:${user}`;

/**
 * Counts the questions of each installation of an app and the tokens of all of them, per UTC day, which is when the
 * free tokens of OpenAI start again. There is one instance, so two questions can't take the same last place.
 *
 * - `reserve`: Takes a question and the most tokens it can cost. Returns null, or why it is refused.
 * - `settle`: Replaces the reserved tokens with the used ones. A question that was not `answered` is given back. One that
 *   was `off_topic` is given back too, but counted: too many of them pause the installation.
 */
export class Quota extends DurableObject {
  constructor(ctx, env) {
    super(ctx, env);
    this.sql = ctx.storage.sql;
    this.sql.exec("CREATE TABLE IF NOT EXISTS used (day TEXT, who TEXT, amount INTEGER, PRIMARY KEY (day, who))");
  }

  reserve(day, user, tokens, { questionsPerDay, offTopicPerDay }) {
    this.sql.exec("DELETE FROM used WHERE day < ?", day);
    if (this.used(day, offTopic(user)) >= offTopicPerDay) return "paused";
    if (this.used(day, user) >= questionsPerDay) return "daily_limit";
    if (this.used(day, "tokens") + tokens > Number(this.env.TOKENS_PER_DAY)) return "busy";
    this.add(day, user, 1);
    this.add(day, "tokens", tokens);
    return null;
  }

  settle(day, user, reserved, used, outcome) {
    this.add(day, "tokens", used - reserved);
    if (outcome !== "answered") this.add(day, user, -1);
    if (outcome === "off_topic") this.add(day, offTopic(user), 1);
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
