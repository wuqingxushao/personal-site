<script setup>
import { ref, onMounted } from "vue";
import { useRouter, useRoute } from "vue-router";
import { storeToRefs } from "pinia";
import { useSiteContentStore } from "@/stores/siteContent";
import { useAuthStore } from "@/stores/auth";
import { useAuthFieldErrors } from "@/composables/useAuthFieldErrors";
import AuthAside from "@/components/AuthAside.vue";
import "@/styles/login-orion.css";

const PASSWORD_MIN = 8;
const USERNAME_PATTERN = /^[a-zA-Z0-9_.-]+$/;

const router = useRouter();
const route = useRoute();
const auth = useAuthStore();
const siteStore = useSiteContentStore();
const { loading, isAuthenticated } = storeToRefs(auth);

const form = ref({ username: "", password: "", confirmPassword: "" });
const error = ref("");
const { fieldErrors, clearField, clearAll } = useAuthFieldErrors([
  "username",
  "password",
  "confirmPassword",
]);

function validateFields() {
  clearAll();
  const username = form.value.username.trim();
  const { password, confirmPassword } = form.value;

  if (!username) {
    fieldErrors.value.username = "请输入用户名";
  } else if (username.length < 3 || username.length > 64) {
    fieldErrors.value.username = "用户名长度为 3–64 个字符";
  } else if (!USERNAME_PATTERN.test(username)) {
    fieldErrors.value.username = "仅允许字母、数字、下划线、点、连字符";
  }

  if (!password) {
    fieldErrors.value.password = "请输入密码";
  } else if (password.length < PASSWORD_MIN) {
    fieldErrors.value.password = `密码至少 ${PASSWORD_MIN} 位`;
  }

  if (!confirmPassword) {
    fieldErrors.value.confirmPassword = "请再次输入密码";
  } else if (password && password !== confirmPassword) {
    fieldErrors.value.confirmPassword = "两次密码不一致";
  }

  return (
    !fieldErrors.value.username &&
    !fieldErrors.value.password &&
    !fieldErrors.value.confirmPassword
  );
}

async function submit() {
  error.value = "";
  if (!validateFields()) return;

  const username = form.value.username.trim();
  const password = form.value.password;

  try {
    await auth.register(username, password);
    const redirect =
      typeof route.query.redirect === "string" ? route.query.redirect : "/admin";
    await router.replace(redirect || "/admin");
  } catch (e) {
    error.value = e?.message ?? "注册失败，请稍后再试";
  }
}

onMounted(() => {
  siteStore.loadSite();
  if (isAuthenticated.value) {
    router.replace(
      typeof route.query.redirect === "string" ? route.query.redirect : "/admin"
    );
  }
});
</script>

<template>
  <div class="orion-login-page">
    <div class="main-canvas">
      <AuthAside class="universe-stage" hint="创建账户后即可登录管理后台" />

      <div class="form-stage is-active" aria-labelledby="orion-register-title">
        <h2 id="orion-register-title">创建账户</h2>
        <p class="sub">注册 {{ siteStore.site?.name ?? "站点" }} 管理账户</p>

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
                :aria-describedby="fieldErrors.username ? 'register-username-error' : undefined"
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
              id="register-username-error"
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
                placeholder="密码（至少 8 位）"
                autocomplete="new-password"
                :disabled="loading"
                :aria-invalid="Boolean(fieldErrors.password)"
                :aria-describedby="fieldErrors.password ? 'register-password-error' : undefined"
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
              id="register-password-error"
              class="field-error"
              role="alert"
            >
              {{ fieldErrors.password }}
            </p>
          </div>

          <div
            class="input"
            :class="{ 'is-invalid': fieldErrors.confirmPassword }"
          >
            <div class="input-shell">
              <input
                v-model="form.confirmPassword"
                type="password"
                name="confirmPassword"
                placeholder="确认密码"
                autocomplete="new-password"
                :disabled="loading"
                :aria-invalid="Boolean(fieldErrors.confirmPassword)"
                :aria-describedby="
                  fieldErrors.confirmPassword ? 'register-confirm-error' : undefined
                "
                @input="clearField('confirmPassword')"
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
              v-if="fieldErrors.confirmPassword"
              id="register-confirm-error"
              class="field-error"
              role="alert"
            >
              {{ fieldErrors.confirmPassword }}
            </p>
          </div>

          <p v-if="error" class="form-error" role="alert">{{ error }}</p>

          <div class="submit-row">
            <button
              type="submit"
              class="submit"
              :disabled="loading"
              :aria-label="loading ? '注册中' : '注册'"
            >
              {{ loading ? "…" : "→" }}
            </button>
            <span class="submit-hint">按 Enter 提交</span>
          </div>

          <p class="auth-footer">
            已有账户？
            <RouterLink class="auth-switch" to="/login">登录</RouterLink>
          </p>
        </form>
      </div>
    </div>
  </div>
</template>
