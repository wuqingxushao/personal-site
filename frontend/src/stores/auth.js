import { defineStore } from "pinia";
import { ref, computed } from "vue";
import {
  login as loginApi,
  register as registerApi,
  fetchMe,
} from "@/api/auth";

const STORAGE_KEY = "personal-site.auth";

function readStored() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw);
    if (!parsed?.token) return null;
    return parsed;
  } catch {
    return null;
  }
}

export const useAuthStore = defineStore("auth", () => {
  const session = ref(readStored());
  const loading = ref(false);

  const isAuthenticated = computed(() => Boolean(session.value?.token));
  const token = computed(() => session.value?.token ?? "");
  const username = computed(() => session.value?.username ?? "");
  const role = computed(() => session.value?.role ?? "");

  function persist(next) {
    session.value = next;
    if (next) {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(next));
    } else {
      localStorage.removeItem(STORAGE_KEY);
    }
  }

  function persistSession(data, name) {
    const next = {
      token: data.token,
      tokenType: data.tokenType,
      expiresInMinutes: data.expiresInMinutes,
      username: name ?? data.username,
      role: data.role,
    };
    persist(next);
    return data;
  }

  async function login(username, password) {
    loading.value = true;
    try {
      const envelope = await loginApi(username, password);
      return persistSession(envelope.data, username);
    } finally {
      loading.value = false;
    }
  }

  async function register(username, password) {
    loading.value = true;
    try {
      const envelope = await registerApi(username, password);
      return persistSession(envelope.data, username);
    } finally {
      loading.value = false;
    }
  }

  async function refreshProfile() {
    if (!token.value) return null;
    const envelope = await fetchMe(token.value);
    const profile = envelope.data;
    persist({
      ...session.value,
      username: profile.username,
      role: profile.role,
    });
    return profile;
  }

  function logout() {
    persist(null);
  }

  return {
    session,
    loading,
    isAuthenticated,
    token,
    username,
    role,
    login,
    register,
    refreshProfile,
    logout,
  };
});
