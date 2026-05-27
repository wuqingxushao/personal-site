import { apiRequest } from "./client";

export function login(username, password) {
  return apiRequest("/api/v1/auth/login", {
    method: "POST",
    body: JSON.stringify({ username, password }),
  });
}

export function register(username, password) {
  return apiRequest("/api/v1/auth/register", {
    method: "POST",
    body: JSON.stringify({ username, password }),
  });
}

export function fetchMe(token) {
  return apiRequest("/api/v1/auth/me", { token });
}

export function changePassword(currentPassword, newPassword, token) {
  return apiRequest("/api/v1/auth/change-password", {
    method: "POST",
    body: JSON.stringify({ currentPassword, newPassword }),
    token,
  });
}
