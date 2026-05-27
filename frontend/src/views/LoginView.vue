<script setup>
import { ref, onMounted } from "vue";
import { useRouter, useRoute } from "vue-router";
import { storeToRefs } from "pinia";
import { useSiteContentStore } from "@/stores/siteContent";
import { useAuthStore } from "@/stores/auth";
import { useAuthFieldErrors } from "@/composables/useAuthFieldErrors";
import AuthAside from "@/components/AuthAside.vue";
import "@/styles/login-orion.css";

const REMEMBER_KEY = "personal-site.login.remember";

const router = useRouter();
const route = useRoute();
const auth = useAuthStore();
const siteStore = useSiteContentStore();
const { loading, isAuthenticated } = storeToRefs(auth);

const form = ref({ username: "", password: "" });
const rememberMe = ref(false);
const error = ref("");
const { fieldErrors, clearField, clearAll } = useAuthFieldErrors([
  "username",
  "password",
]);

function validateFields() {
  clearAll();
  const username = form.value.username.trim();
  if (!username) fieldErrors.value.username = "请输入用户名";
  if (!form.value.password) fieldErrors.value.password = "请输入密码";
  return !fieldErrors.value.username && !fieldErrors.value.password;
}

function loadRemembered() {
  try {
    const raw = localStorage.getItem(REMEMBER_KEY);
    if (!raw) return;
    const parsed = JSON.parse(raw);
    if (parsed?.username) form.value.username = parsed.username;
    rememberMe.value = Boolean(parsed?.remember);
  } catch {
    /* ignore */
  }
}

function saveRemembered() {
  if (rememberMe.value) {
    localStorage.setItem(
      REMEMBER_KEY,
      JSON.stringify({
        remember: true,
        username: form.value.username.trim(),
      })
    );
  } else {
    localStorage.removeItem(REMEMBER_KEY);
  }
}

async function submit() {
  error.value = "";
  if (!validateFields()) return;

  const username = form.value.username.trim();
  const password = form.value.password;

  try {
    await auth.login(username, password);
    saveRemembered();
    const redirect =
      typeof route.query.redirect === "string" ? route.query.redirect : "/admin";
    await router.replace(redirect || "/admin");
  } catch (e) {
    error.value = e?.message ?? "登录失败，请稍后再试";
  }
}

onMounted(() => {
  siteStore.loadSite();
  if (isAuthenticated.value) {
    router.replace(
      typeof route.query.redirect === "string" ? route.query.redirect : "/admin"
    );
    return;
  }

  loadRemembered();
});
</script>

<template>
  <div class="orion-login-page">
    <div class="main-canvas">
      <AuthAside class="universe-stage" />

      <div class="form-stage is-active" aria-labelledby="orion-login-title">
        <h2 id="orion-login-title">欢迎回来</h2>
        <p class="sub">登录 {{ siteStore.site?.name ?? "站点" }} 管理账户</p>

        <form novalidate @submit.prevent="submit">
          <div
            class="input"
            :class="{ 'is-invalid': fieldErrors.username }"
          >
            <div class="input-shell">
              <input
                v-model="form.username"
                type="text"
                name="username"
                placeholder="用户名"
                autocomplete="username"
                :disabled="loading"
                :aria-invalid="Boolean(fieldErrors.username)"
                :aria-describedby="fieldErrors.username ? 'login-username-error' : undefined"
                @input="clearField('username')"
              />
              <svg
                class="icon"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                stroke-width="2.5"
                aria-hidden="true"
              >
                <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" />
                <circle cx="12" cy="7" r="4" />
              </svg>
            </div>
            <p
              v-if="fieldErrors.username"
              id="login-username-error"
              class="field-error"
              role="alert"
            >
              {{ fieldErrors.username }}
            </p>
          </div>

          <div
            class="input"
            :class="{ 'is-invalid': fieldErrors.password }"
          >
            <div class="input-shell">
              <input
                v-model="form.password"
                type="password"
                name="password"
                placeholder="密码"
                autocomplete="current-password"
                :disabled="loading"
                :aria-invalid="Boolean(fieldErrors.password)"
                :aria-describedby="fieldErrors.password ? 'login-password-error' : undefined"
                @input="clearField('password')"
              />
              <svg
                class="icon"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                stroke-width="2.5"
                aria-hidden="true"
              >
                <rect x="3" y="11" width="18" height="11" rx="2" />
                <path d="M7 11V7a5 5 0 0 1 10 0v4" />
              </svg>
            </div>
            <p
              v-if="fieldErrors.password"
              id="login-password-error"
              class="field-error"
              role="alert"
            >
              {{ fieldErrors.password }}
            </p>
          </div>

          <p v-if="error" class="form-error" role="alert">{{ error }}</p>

          <div class="actions">
            <label class="remember">
              <input v-model="rememberMe" type="checkbox" :disabled="loading" />
              记住我
            </label>
          </div>

          <div class="submit-row">
            <button
              type="submit"
              class="submit"
              :disabled="loading"
              :aria-label="loading ? '登录中' : '登录'"
            >
              {{ loading ? "…" : "→" }}
            </button>
            <span class="submit-hint">按 Enter 提交</span>
          </div>

          <p class="auth-footer">
            还没有账户？
            <RouterLink class="auth-switch" to="/register">注册</RouterLink>
          </p>
        </form>
      </div>
    </div>
  </div>
</template>
