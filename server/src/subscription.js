/** What Google Play answers for a subscription that still counts. A canceled one was paid until it ends. */
const PAID = ["SUBSCRIPTION_STATE_ACTIVE", "SUBSCRIPTION_STATE_IN_GRACE_PERIOD", "SUBSCRIPTION_STATE_CANCELED"];
const HOUR = 3_600_000;

/** How long an answer of Google is used. A refund ends a subscription early, and a payment can bring one back. */
const PAID_IS_KNOWN_FOR = 6 * HOUR;
const UNPAID_IS_KNOWN_FOR = HOUR / 6;

export const isToken = (value) => typeof value === "string" && /^[\w.-]{20,1000}$/.test(value);

/**
 * Whether the subscription is paid now.
 *
 * - `google`: From `googlePlay`.
 * - `known`: The last answer as `{ until, checked }`, if there is one, and `keep` saves a new one.
 * - `isNew`: Asks Google again, for someone who has just paid.
 *
 * When Google can't be reached, a subscription that was paid until later still counts.
 */
export async function isPaid(token, google, { known, keep, isNew = false, now = Date.now() }) {
  const wasPaid = known && known.until > now;
  if (!isNew && known && now - known.checked < (wasPaid ? PAID_IS_KNOWN_FOR : UNPAID_IS_KNOWN_FOR)) return wasPaid;
  let until;
  try {
    until = await google.paidUntil(token);
  } catch (error) {
    if (wasPaid) return true;
    throw error;
  }
  await keep({ until, checked: now });
  return until > now;
}

/**
 * Google Play's own record of a purchase, so an app can't invent one.
 *
 * - `account`: The service account, as the JSON that Google Cloud gives.
 * - `paidUntil`: 0 when there is no such subscription, or it isn't paid. Google gives the money back after three days if
 *   nobody confirms a purchase, so a new one is confirmed here.
 */
export function googlePlay(account, { packageName, product }, api, load = fetch) {
  const purchases = `${api}/androidpublisher/v3/applications/${packageName}/purchases`;
  const call = async (method, address) =>
    load(address, {
      method, headers: { authorization: `Bearer ${await accessToken(account, load)}` }, signal: AbortSignal.timeout(6_000),
    });
  return {
    async paidUntil(token) {
      const response = await call("GET", `${purchases}/subscriptionsv2/tokens/${token}`);
      if ([400, 404, 410].includes(response.status)) return 0;
      if (!response.ok) throw new Error(`Google Play ${response.status}`);
      const { subscriptionState, acknowledgementState, lineItems = [] } = await response.json();
      const item = lineItems.find((it) => it.productId === product);
      if (!item || !PAID.includes(subscriptionState)) return 0;
      if (acknowledgementState === "ACKNOWLEDGEMENT_STATE_PENDING") {
        const confirmed = await call("POST", `${purchases}/subscriptions/${product}/tokens/${token}:acknowledge`);
        if (!confirmed.ok) throw new Error(`Google Play ${confirmed.status}`);
      }
      return Date.parse(item.expiryTime);
    },
  };
}

let access = { value: "", until: 0 };

/** Google's access tokens are valid for an hour. */
async function accessToken({ client_email, private_key, token_uri }, load) {
  if (access.until > Date.now()) return access.value;
  const now = Math.floor(Date.now() / 1000);
  const claims = { iss: client_email, scope: "https://www.googleapis.com/auth/androidpublisher", aud: token_uri, iat: now, exp: now + 3600 };
  const content = `${encoded(JSON.stringify({ alg: "RS256", typ: "JWT" }))}.${encoded(JSON.stringify(claims))}`;
  const der = Uint8Array.from(atob(private_key.replace(/-----[^-]+-----|\s/g, "")), (it) => it.charCodeAt(0));
  const algorithm = { name: "RSASSA-PKCS1-v1_5", hash: "SHA-256" };
  const key = await crypto.subtle.importKey("pkcs8", der, algorithm, false, ["sign"]);
  const signature = await crypto.subtle.sign(algorithm, key, new TextEncoder().encode(content));
  const response = await load(token_uri, {
    method: "POST",
    body: new URLSearchParams({
      grant_type: "urn:ietf:params:oauth:grant-type:jwt-bearer",
      assertion: `${content}.${encoded(String.fromCharCode(...new Uint8Array(signature)))}`,
    }),
    signal: AbortSignal.timeout(6_000),
  });
  if (!response.ok) throw new Error(`Google sign-in ${response.status}`);
  const { access_token, expires_in } = await response.json();
  access = { value: access_token, until: Date.now() + (expires_in - 60) * 1000 };
  return access.value;
}

const encoded = (text) => btoa(text).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/, "");
