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

function adminRequest(path, options = {}, token) {
  return apiRequest(path, { ...options, token });
}

export function adminListProjects(token) {
  return adminRequest("/api/v1/admin/projects", {}, token);
}

export function adminGetProject(id, token) {
  return adminRequest(`/api/v1/admin/projects/${id}`, {}, token);
}

export function adminCreateProject(body, token) {
  return adminRequest("/api/v1/admin/projects", {
    method: "POST",
    body: JSON.stringify(body),
  }, token);
}

export function adminUpdateProject(id, body, token) {
  return adminRequest(`/api/v1/admin/projects/${id}`, {
    method: "PUT",
    body: JSON.stringify(body),
  }, token);
}

export function adminDeleteProject(id, token) {
  return adminRequest(`/api/v1/admin/projects/${id}`, { method: "DELETE" }, token);
}

export function adminListPosts(token) {
  return adminRequest("/api/v1/admin/posts", {}, token);
}

export function adminGetPost(id, token) {
  return adminRequest(`/api/v1/admin/posts/${id}`, {}, token);
}

export function adminCreatePost(body, token) {
  return adminRequest("/api/v1/admin/posts", {
    method: "POST",
    body: JSON.stringify(body),
  }, token);
}

export function adminUpdatePost(id, body, token) {
  return adminRequest(`/api/v1/admin/posts/${id}`, {
    method: "PUT",
    body: JSON.stringify(body),
  }, token);
}

export function adminDeletePost(id, token) {
  return adminRequest(`/api/v1/admin/posts/${id}`, { method: "DELETE" }, token);
}

export function adminGetAbout(token) {
  return adminRequest("/api/v1/admin/about", {}, token);
}

export function adminUpdateAbout(body, token) {
  return adminRequest("/api/v1/admin/about", {
    method: "PUT",
    body: JSON.stringify(body),
  }, token);
}

export function adminGetSite(token) {
  return adminRequest("/api/v1/admin/site", {}, token);
}

export function adminUpdateSite(body, token) {
  return adminRequest("/api/v1/admin/site", {
    method: "PUT",
    body: JSON.stringify(body),
  }, token);
}

export function adminUpdateMedia(id, body, token) {
  return adminRequest(`/api/v1/admin/media/${id}`, {
    method: "PATCH",
    body: JSON.stringify(body),
  }, token);
}

export function adminListMessages(token) {
  return adminRequest("/api/v1/admin/contact-messages", {}, token);
}

export function adminUpdateMessageStatus(id, status, token) {
  return adminRequest(`/api/v1/admin/contact-messages/${id}/status`, {
    method: "PATCH",
    body: JSON.stringify({ status }),
  }, token);
}

export function adminListMedia({ page, size, mimeType } = {}, token) {
  return adminRequest(`/api/v1/admin/media${qs({ page, size, mimeType })}`, {}, token);
}

export function adminGetMedia(id, token) {
  return adminRequest(`/api/v1/admin/media/${id}`, {}, token);
}

export function adminUploadMedia(file, token, purpose) {
  const body = new FormData();
  body.append("file", file);
  if (purpose) body.append("purpose", purpose);
  return adminRequest("/api/v1/admin/media/upload", { method: "POST", body }, token);
}

export function adminListApiLogs({ page, size } = {}, token) {
  return adminRequest(`/api/v1/admin/api-logs${qs({ page, size })}`, {}, token);
}

export function adminGetApiLog(id, token) {
  return adminRequest(`/api/v1/admin/api-logs/${id}`, {}, token);
}

export function adminDeleteMedia(id, token) {
  return adminRequest(`/api/v1/admin/media/${id}`, { method: "DELETE" }, token);
}

export function adminListUsers(token) {
  return adminRequest("/api/v1/admin/users", {}, token);
}

export function adminCreateUser(body, token) {
  return adminRequest("/api/v1/admin/users", {
    method: "POST",
    body: JSON.stringify(body),
  }, token);
}

export function adminUpdateUser(id, body, token) {
  return adminRequest(`/api/v1/admin/users/${id}`, {
    method: "PATCH",
    body: JSON.stringify(body),
  }, token);
}

export function adminDeleteUser(id, token) {
  return adminRequest(`/api/v1/admin/users/${id}`, { method: "DELETE" }, token);
}

export function adminGetWeatherPreferences(token) {
  return adminRequest("/api/v1/admin/weather/preferences", {}, token);
}

export function adminUpdateWeatherPreferences(body, token) {
  return adminRequest("/api/v1/admin/weather/preferences", {
    method: "PUT",
    body: JSON.stringify(body),
  }, token);
}

export function adminSetWeatherCustomBackground(weatherType, mediaId, token) {
  return adminRequest(
    `/api/v1/admin/weather/preferences/custom-background/${encodeURIComponent(weatherType)}`,
    { method: "PUT", body: JSON.stringify({ mediaId }) },
    token
  );
}

export function adminClearWeatherCustomBackground(weatherType, token) {
  return adminRequest(
    `/api/v1/admin/weather/preferences/custom-background/${encodeURIComponent(weatherType)}`,
    { method: "DELETE" },
    token
  );
}

export function adminSetWeatherPresetBackground(weatherType, presetId, mediaId, token) {
  return adminRequest(
    `/api/v1/admin/weather/preferences/preset-background/${encodeURIComponent(weatherType)}/${encodeURIComponent(presetId)}`,
    { method: "PUT", body: JSON.stringify({ mediaId }) },
    token
  );
}

export function adminClearWeatherPresetBackground(weatherType, presetId, token) {
  return adminRequest(
    `/api/v1/admin/weather/preferences/preset-background/${encodeURIComponent(weatherType)}/${encodeURIComponent(presetId)}`,
    { method: "DELETE" },
    token
  );
}
