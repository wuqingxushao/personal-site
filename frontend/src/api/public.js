import { apiRequest } from "./client";

function qs(params) {
  const search = new URLSearchParams();
  Object.entries(params ?? {}).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== "") {
      search.set(key, String(value));
    }
  });
  const query = search.toString();
  return query ? `?${query}` : "";
}

export function fetchSite() {
  return apiRequest("/api/v1/public/site");
}

export function fetchAbout() {
  return apiRequest("/api/v1/public/about");
}

export function fetchProjects({ type, page, size } = {}) {
  return apiRequest(`/api/v1/public/projects${qs({ type, page, size })}`);
}

export function fetchProject(slug, type = "work") {
  return apiRequest(`/api/v1/public/projects/${encodeURIComponent(slug)}${qs({ type })}`);
}

export function fetchLab({ page, size } = {}) {
  return apiRequest(`/api/v1/public/lab${qs({ page, size })}`);
}

export function fetchPosts({ page, size } = {}) {
  return apiRequest(`/api/v1/public/posts${qs({ page, size })}`);
}

export function fetchPost(slug) {
  return apiRequest(`/api/v1/public/posts/${encodeURIComponent(slug)}`);
}

export function recordProjectView(slug, type = "work") {
  return apiRequest(
    `/api/v1/public/projects/${encodeURIComponent(slug)}/view${qs({ type })}`,
    { method: "POST" }
  );
}

export function recordPostView(slug) {
  return apiRequest(`/api/v1/public/posts/${encodeURIComponent(slug)}/view`, {
    method: "POST",
  });
}

export function fetchWeatherAt(lat, lon) {
  const params = new URLSearchParams({
    lat: String(lat),
    lon: String(lon),
  });
  return apiRequest(`/api/v1/public/weather?${params}`);
}

/** 按访问 IP 近似定位（本地开发常不可用，优先用浏览器定位 + fetchWeatherAt） */
export function fetchWeatherCurrent() {
  return apiRequest("/api/v1/public/weather/current");
}

export function searchWeatherPlaces(q) {
  const params = new URLSearchParams({ q: String(q).trim() });
  return apiRequest(`/api/v1/public/weather/places?${params}`);
}

/** 仅返回全站共享资源（如各天气档自定义背景图），不含访客位置 */
export function fetchWeatherPreferences() {
  return apiRequest("/api/v1/public/weather/preferences");
}

export function uploadWeatherCustomBackground(weatherType, file, token) {
  const body = new FormData();
  body.append("file", file);
  return apiRequest(
    `/api/v1/public/weather/preferences/custom-background/${encodeURIComponent(weatherType)}`,
    { method: "POST", body, token }
  );
}

export function clearWeatherCustomBackground(weatherType, token) {
  return apiRequest(
    `/api/v1/public/weather/preferences/custom-background/${encodeURIComponent(weatherType)}`,
    { method: "DELETE", token }
  );
}

export function submitContact(body) {
  return apiRequest("/api/v1/public/contact", {
    method: "POST",
    body: JSON.stringify(body),
  });
}
