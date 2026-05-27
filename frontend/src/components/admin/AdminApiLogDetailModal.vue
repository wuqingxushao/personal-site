<script setup>
import { watch, onUnmounted } from "vue";
import { formatApiLogText } from "@/utils/formatApiLog";

const props = defineProps({
  open: { type: Boolean, default: false },
  loading: { type: Boolean, default: false },
  log: { type: Object, default: null },
});

const emit = defineEmits(["close"]);

function formatTime(value) {
  if (!value) return "—";
  const d = new Date(value);
  if (Number.isNaN(d.getTime())) return value;
  return d.toLocaleString("zh-CN");
}

function onKeydown(event) {
  if (event.key === "Escape") {
    emit("close");
  }
}

watch(
  () => props.open,
  (isOpen) => {
    if (isOpen) {
      document.addEventListener("keydown", onKeydown);
      document.body.style.overflow = "hidden";
    } else {
      document.removeEventListener("keydown", onKeydown);
      document.body.style.overflow = "";
    }
  }
);

onUnmounted(() => {
  document.removeEventListener("keydown", onKeydown);
  document.body.style.overflow = "";
});
</script>

<template>
  <Teleport to="body">
    <div
      v-if="open"
      class="admin-lightbox admin-api-log-modal"
      role="presentation"
      @click.self="emit('close')"
    >
      <div
        class="admin-lightbox__panel admin-api-log-modal__panel"
        role="dialog"
        aria-modal="true"
        aria-label="请求详情"
      >
        <header class="admin-api-log-modal__head">
          <h3 class="admin-api-log-modal__title">请求详情</h3>
          <button type="button" class="admin-btn" @click="emit('close')">关闭</button>
        </header>

        <p v-if="loading" class="admin-muted">加载中…</p>

        <template v-else-if="log">
          <p class="admin-api-log-modal__summary">
            <strong>{{ log.method }}</strong> {{ log.uri }}
          </p>
          <p v-if="log.queryString" class="admin-muted">Query: {{ log.queryString }}</p>
          <p class="admin-muted">
            {{ log.responseStatus }} · {{ log.durationMs }}ms · {{ log.clientIp }} ·
            {{ log.username || "匿名" }} · {{ formatTime(log.createdAt) }}
          </p>

          <h4 class="admin-api-log-modal__section">请求头</h4>
          <pre class="admin-api-log-modal__code">{{ formatApiLogText(log.requestHeaders) }}</pre>

          <h4 class="admin-api-log-modal__section">请求体</h4>
          <pre class="admin-api-log-modal__code">{{ formatApiLogText(log.requestBody) }}</pre>

          <h4 class="admin-api-log-modal__section">响应体</h4>
          <pre class="admin-api-log-modal__code">{{ formatApiLogText(log.responseBody) }}</pre>
        </template>
      </div>
    </div>
  </Teleport>
</template>

<style scoped>
.admin-api-log-modal__panel {
  width: min(52rem, calc(100vw - 2rem));
  max-height: min(90vh, 52rem);
  overflow: auto;
  padding: 1rem 1.1rem 1.25rem;
  align-items: stretch;
}

.admin-api-log-modal__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.75rem;
  margin-bottom: 0.85rem;
}

.admin-api-log-modal__title {
  margin: 0;
  font-size: 1rem;
  font-weight: 500;
}

.admin-api-log-modal__summary {
  margin: 0 0 0.35rem;
  word-break: break-word;
}

.admin-api-log-modal__section {
  margin: 0.85rem 0 0.35rem;
  font-size: 0.82rem;
  font-weight: 500;
  color: var(--admin-muted, var(--muted));
}

.admin-api-log-modal__code {
  margin: 0;
  padding: 0.75rem;
  max-height: 12rem;
  overflow: auto;
  border-radius: 0.45rem;
  background: rgba(0, 0, 0, 0.35);
  font-family: ui-monospace, "Cascadia Code", "Segoe UI Mono", monospace;
  font-size: 0.75rem;
  line-height: 1.45;
  white-space: pre-wrap;
  word-break: break-word;
  unicode-bidi: plaintext;
}
</style>
