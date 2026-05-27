<script setup>
import { ref, onMounted } from "vue";
import { storeToRefs } from "pinia";
import { useAuthStore } from "@/stores/auth";
import {
  adminListUsers,
  adminCreateUser,
  adminUpdateUser,
  adminDeleteUser,
} from "@/api/admin";
import AdminPageHead from "@/components/admin/AdminPageHead.vue";
import AdminAlert from "@/components/admin/AdminAlert.vue";
import AdminEmpty from "@/components/admin/AdminEmpty.vue";

const auth = useAuthStore();
const { token } = storeToRefs(auth);

const users = ref([]);
const loading = ref(true);
const error = ref("");
const success = ref("");

const showCreate = ref(false);
const createForm = ref({ username: "", password: "", passwordConfirm: "" });
const savingCreate = ref(false);

const resetUserId = ref(null);
const resetPassword = ref("");
const resetPasswordConfirm = ref("");
const savingReset = ref(false);

async function load() {
  loading.value = true;
  error.value = "";
  try {
    const res = await adminListUsers(token.value);
    users.value = res.data ?? [];
  } catch (e) {
    error.value = e?.message ?? "加载失败";
  } finally {
    loading.value = false;
  }
}

function formatDate(value) {
  if (!value) return "—";
  return String(value).replace("T", " ").slice(0, 16);
}

function openCreate() {
  showCreate.value = true;
  createForm.value = { username: "", password: "", passwordConfirm: "" };
  resetUserId.value = null;
  success.value = "";
}

function cancelCreate() {
  showCreate.value = false;
  createForm.value = { username: "", password: "", passwordConfirm: "" };
}

function openReset(user) {
  resetUserId.value = user.id;
  resetPassword.value = "";
  resetPasswordConfirm.value = "";
  showCreate.value = false;
  success.value = "";
}

function cancelReset() {
  resetUserId.value = null;
}

async function submitCreate() {
  const { username, password, passwordConfirm } = createForm.value;
  if (!username.trim()) {
    error.value = "请填写用户名";
    return;
  }
  if (password !== passwordConfirm) {
    error.value = "两次输入的密码不一致";
    return;
  }
  savingCreate.value = true;
  error.value = "";
  success.value = "";
  try {
    await adminCreateUser(
      { username: username.trim(), password, role: "ADMIN" },
      token.value
    );
    success.value = "账号已创建";
    cancelCreate();
    await load();
  } catch (e) {
    error.value = e?.message ?? "创建失败";
  } finally {
    savingCreate.value = false;
  }
}

async function submitReset() {
  if (resetPassword.value !== resetPasswordConfirm.value) {
    error.value = "两次输入的密码不一致";
    return;
  }
  savingReset.value = true;
  error.value = "";
  success.value = "";
  try {
    await adminUpdateUser(resetUserId.value, { password: resetPassword.value }, token.value);
    success.value = "密码已更新";
    cancelReset();
  } catch (e) {
    error.value = e?.message ?? "重置失败";
  } finally {
    savingReset.value = false;
  }
}

async function remove(user) {
  if (user.currentUser) return;
  if (!confirm(`确定删除账号「${user.username}」？`)) return;
  error.value = "";
  success.value = "";
  try {
    await adminDeleteUser(user.id, token.value);
    success.value = "已删除";
    await load();
  } catch (e) {
    error.value = e?.message ?? "删除失败";
  }
}

onMounted(load);
</script>

<template>
  <div>
    <AdminPageHead
      title="账号"
      lead="管理可登录管理后台的账户。账号保存在 MySQL 数据库中。"
    >
      <template #actions>
        <button type="button" class="admin-btn admin-btn--primary" @click="openCreate">
          新建账号
        </button>
      </template>
    </AdminPageHead>

    <AdminAlert v-if="error" role="alert">{{ error }}</AdminAlert>
    <p v-if="success" class="admin-form-hint admin-form-hint--success">{{ success }}</p>

    <div v-if="showCreate" class="admin-panel admin-panel--section">
      <h2 class="admin-form-section__title">新建账号</h2>
      <form class="admin-form admin-form--compact" @submit.prevent="submitCreate">
        <div class="admin-form-row">
          <label>
            用户名
            <input v-model="createForm.username" type="text" autocomplete="off" required />
          </label>
          <label>
            密码
            <input v-model="createForm.password" type="password" autocomplete="new-password" required />
          </label>
          <label>
            确认密码
            <input
              v-model="createForm.passwordConfirm"
              type="password"
              autocomplete="new-password"
              required
            />
          </label>
        </div>
        <p class="admin-form-hint">密码至少 8 位，且需同时包含字母和数字。</p>
        <div class="admin-form-footer">
          <button type="button" class="admin-btn" @click="cancelCreate">取消</button>
          <button type="submit" class="admin-btn admin-btn--primary" :disabled="savingCreate">
            {{ savingCreate ? "创建中…" : "创建" }}
          </button>
        </div>
      </form>
    </div>

    <div v-if="resetUserId" class="admin-panel admin-panel--section">
      <h2 class="admin-form-section__title">重置密码</h2>
      <form class="admin-form admin-form--compact" @submit.prevent="submitReset">
        <div class="admin-form-row">
          <label>
            新密码
            <input v-model="resetPassword" type="password" autocomplete="new-password" required />
          </label>
          <label>
            确认密码
            <input
              v-model="resetPasswordConfirm"
              type="password"
              autocomplete="new-password"
              required
            />
          </label>
        </div>
        <div class="admin-form-footer">
          <button type="button" class="admin-btn" @click="cancelReset">取消</button>
          <button type="submit" class="admin-btn admin-btn--primary" :disabled="savingReset">
            {{ savingReset ? "保存中…" : "保存密码" }}
          </button>
        </div>
      </form>
    </div>

    <div class="admin-panel">
      <AdminEmpty v-if="loading">加载中…</AdminEmpty>
      <AdminEmpty v-else-if="!users.length">暂无账号。</AdminEmpty>
      <table v-else class="admin-table">
        <thead>
          <tr>
            <th>用户名</th>
            <th>角色</th>
            <th>创建时间</th>
            <th />
          </tr>
        </thead>
        <tbody>
          <tr v-for="user in users" :key="user.id">
            <td>
              <div class="admin-table__title">
                {{ user.username }}
                <span v-if="user.currentUser" class="admin-badge admin-badge--published">当前</span>
              </div>
            </td>
            <td>{{ user.role }}</td>
            <td>{{ formatDate(user.createdAt) }}</td>
            <td>
              <div class="admin-actions-inline">
                <button type="button" class="admin-btn admin-btn--sm" @click="openReset(user)">
                  重置密码
                </button>
                <button
                  type="button"
                  class="admin-btn admin-btn--sm admin-btn--danger"
                  :disabled="user.currentUser"
                  :title="user.currentUser ? '不能删除当前登录账号' : undefined"
                  @click="remove(user)"
                >
                  删除
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>
