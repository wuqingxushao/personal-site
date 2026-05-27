/** 浏览器内始终走同源 /api（Vite 或生产反代）；避免误配 VITE_API_BASE 直连 8080 失败 */
function resolveApiBase() {
  if (typeof window !== "undefined") {
    return "";
  }
  return import.meta.env.VITE_API_BASE ?? "";
}

const API_BASE = resolveApiBase();
const UPLOAD_TIMEOUT_MS = 10 * 60 * 1000;

async function fetchWithRetry(url, init, retries = 1) {
  const isFormData =
    typeof FormData !== "undefined" && init?.body instanceof FormData;
  const maxRetries = isFormData ? 0 : retries;
  let lastError;
  for (let attempt = 0; attempt <= maxRetries; attempt += 1) {
    try {
      return await fetch(url, init);
    } catch (err) {
      lastError = err;
      if (attempt < maxRetries) {
        await new Promise((r) => setTimeout(r, 400));
      }
    }
  }
  throw lastError;
}

function uploadFetchError(err) {
  if (err?.name === "AbortError") {
    return new Error("上传超时，请检查网络后重试");
  }
  return new Error(
    "上传失败，请确认后端已重启并支持 30MB 以内图片；若文件接近上限请稍等片刻"
  );
}

export async function apiRequest(path, options = {}) {
  const {
    token,
    headers: optionHeaders,
    uploadTimeoutMs,
    ...fetchOptions
  } = options;
  const headers = new Headers(optionHeaders ?? {});
  const isFormData =
    typeof FormData !== "undefined" && fetchOptions.body instanceof FormData;
  if (fetchOptions.body && !isFormData && !headers.has("Content-Type")) {
    headers.set("Content-Type", "application/json");
  }

  if (token) {
    headers.set("Authorization", `Bearer ${token}`);
  }

  let uploadAbortController;
  let timeoutId;
  const fetchInit = { ...fetchOptions, headers };
  if (isFormData && !fetchInit.signal) {
    uploadAbortController = new AbortController();
    fetchInit.signal = uploadAbortController.signal;
    timeoutId = setTimeout(
      () => uploadAbortController.abort(),
      uploadTimeoutMs ?? UPLOAD_TIMEOUT_MS
    );
  }

  let res;
  try {
    res = await fetchWithRetry(`${API_BASE}${path}`, fetchInit);
  } catch (err) {
    if (isFormData) {
      throw uploadFetchError(err);
    }
    const hint =
      typeof window !== "undefined" && window.location?.origin
        ? `（当前页面 ${window.location.origin}，请确认后端 http://localhost:8080 已启动且 npm run dev 在运行）`
        : "";
    throw new Error(
      `无法连接 API，请确认后端已启动（默认 http://localhost:8080）${hint}`
    );
  } finally {
    if (timeoutId) clearTimeout(timeoutId);
  }
  let payload = null;
  const text = await res.text();
  if (text) {
    try {
      payload = JSON.parse(text);
    } catch {
      if (res.status >= 500 && !text.trim().startsWith("{")) {
        throw new Error(
          "API 无响应或代理失败，请确认后端已启动（默认 http://localhost:8080）"
        );
      }
      throw new Error("服务器返回了无法解析的响应");
    }
  }

  if (!res.ok) {
    const message =
      payload?.error?.message ??
      payload?.message ??
      (res.status >= 500 && !payload
        ? "API 无响应或代理失败，请确认后端已启动（默认 http://localhost:8080）"
        : `请求失败（${res.status}）`);
    throw new Error(message);
  }

  if (payload && payload.success === false) {
    throw new Error(payload.error?.message ?? "操作失败");
  }

  return payload;
}
