/** Unwrap Pinia computed/ref or raw token string from getToken(). */
export function resolveAuthToken(getToken) {
  let value = typeof getToken === "function" ? getToken() : getToken;
  while (value != null && typeof value === "object" && "value" in value) {
    value = value.value;
  }
  return typeof value === "string" ? value : "";
}
