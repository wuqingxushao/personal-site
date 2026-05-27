const rawBase =
  typeof window !== "undefined" ? "" : (import.meta.env.VITE_API_BASE ?? "");
const API_BASE = rawBase.replace(/\/$/, "");

/**
 * 媒体 URL：开发环境优先走 Vite 同源代理（/uploads、/api），避免跨域与错误端口。
 */
export function mediaUrl(path) {
  if (!path) return "";
  if (path.startsWith("http://") || path.startsWith("https://")) return path;
  const normalized = path.startsWith("/") ? path : `/${path}`;
  if (import.meta.env.DEV && normalized.startsWith("/uploads/")) {
    return normalized;
  }
  return `${API_BASE}${normalized}`;
}