/** What the model calls instead of answering, so that the app can say it in its own words and the server can count it. */
export const OFF_TOPIC = {
  type: "function",
  name: "off_topic",
  description: "Refuses a question that is about something you don't help with. Ends the conversation turn.",
  strict: true,
  parameters: { type: "object", properties: {}, required: [], additionalProperties: false },
};

export const isOffTopic = (calls) => calls.length > 0 && calls.every((call) => call.name === OFF_TOPIC.name);
