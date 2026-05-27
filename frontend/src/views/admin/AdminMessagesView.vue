<script setup>
import { ref, onMounted } from "vue";
import { storeToRefs } from "pinia";
import { useAuthStore } from "@/stores/auth";
import { adminListMessages, adminUpdateMessageStatus } from "@/api/admin";
import AdminPageHead from "@/components/admin/AdminPageHead.vue";
import AdminAlert from "@/components/admin/AdminAlert.vue";
import AdminEmpty from "@/components/admin/AdminEmpty.vue";

const emit = defineEmits(["messages-updated"]);

const auth = useAuthStore();
const { token } = storeToRefs(auth);

const messages = ref([]);
const loading = ref(true);
const error = ref("");

async function load() {
  loading.value = true;
  error.value = "";
  try {
    const res = await adminListMessages(token.value);
    messages.value = (res.data ?? []).sort((a, b) =>
      String(b.createdAt ?? "").localeCompare(String(a.createdAt ?? ""))
    );
  } catch (e) {
    error.value = e?.message ?? "加载失败";
  } finally {
    loading.value = false;
  }
}

async function markRead(id) {
  try {
    await adminUpdateMessageStatus(id, "read", token.value);
    const item = messages.value.find((m) => m.id === id);
    if (item) item.status = "read";
    emit("messages-updated");
  } catch (e) {
    error.value = e?.message ?? "更新失败";
  }
}

function formatDate(value) {
  if (!value) return "";
  return String(value).replace("T", " ").slice(0, 16);
}

onMounted(load);
</script>

<template>
  <div>
    <AdminPageHead title="留言" lead="来自联系表单的收件箱，按时间倒序排列。" />

    <AdminAlert v-if="error">{{ error }}</AdminAlert>

    <div class="admin-panel">
      <AdminEmpty v-if="loading">加载中…</AdminEmpty>
      <AdminEmpty v-else-if="!messages.length">暂无留言。</AdminEmpty>
      <div v-else class="admin-message-list">
        <article v-for="msg in messages" :key="msg.id" class="admin-message-item">
          <div class="admin-message-item__head">
            <div>
              <h3 class="admin-message-item__subject">{{ msg.subject }}</h3>
              <p class="admin-message-item__meta">
                {{ msg.name }} · {{ msg.email }} · {{ formatDate(msg.createdAt) }}
              </p>
            </div>
            <span
              class="admin-badge"
              :class="msg.status === 'read' ? 'admin-badge--read' : 'admin-badge--unread'"
            >
              {{ msg.status === "read" ? "已读" : "未读" }}
            </span>
          </div>
          <p class="admin-message-item__body">{{ msg.body }}</p>
          <div v-if="msg.status !== 'read'" class="admin-message-item__actions">
            <button type="button" class="admin-btn admin-btn--sm" @click="markRead(msg.id)">
              标为已读
            </button>
          </div>
        </article>
      </div>
    </div>
  </div>
</template>
