<script setup>
import { ref, computed, onMounted } from "vue";
import { storeToRefs } from "pinia";
import { useAuthStore } from "@/stores/auth";
import { adminListMedia, adminUploadMedia, adminDeleteMedia } from "@/api/admin";
import { mediaUrl } from "@/utils/mediaUrl";
import AdminPageHead from "@/components/admin/AdminPageHead.vue";
import AdminAlert from "@/components/admin/AdminAlert.vue";
import AdminEmpty from "@/components/admin/AdminEmpty.vue";
import AdminImagePreviewModal from "@/components/admin/AdminImagePreviewModal.vue";

const auth = useAuthStore();
const { token } = storeToRefs(auth);

const items = ref([]);
const total = ref(0);
const loading = ref(true);
const uploading = ref(false);
const error = ref("");
const brokenIds = ref(new Set());
const previewItem = ref(null);

const previewOpen = computed(() => previewItem.value != null);
const previewSrc = computed(() =>
  previewItem.value ? mediaUrl(previewItem.value.url) : ""
);
const previewTitle = computed(() =>
  previewItem.value ? displayName(previewItem.value) : ""
);

function markBroken(id) {
  brokenIds.value = new Set([...brokenIds.value, id]);
}

function displayName(item) {
  const fromUrl = item.url?.split("/").pop()?.split("?")[0];
  if (fromUrl) return decodeURIComponent(fromUrl);
  return item.altText?.trim() || "未命名";
}

function canPreview(item) {
  return item.mimeType?.startsWith("image/") && !brokenIds.value.has(item.id);
}

function openPreview(item) {
  if (!canPreview(item)) return;
  previewItem.value = item;
}

function closePreview() {
  previewItem.value = null;
}

async function load() {
  loading.value = true;
  error.value = "";
  try {
    const res = await adminListMedia({ page: 1, size: 50 }, token.value);
    items.value = res.data ?? [];
    total.value = res.meta?.total ?? items.value.length;
  } catch (e) {
    error.value = e?.message ?? "加载失败";
  } finally {
    loading.value = false;
  }
}

async function onFileChange(event) {
  const file = event.target.files?.[0];
  event.target.value = "";
  if (!file) return;
  uploading.value = true;
  error.value = "";
  try {
    await adminUploadMedia(file, token.value, "media-library");
    await load();
  } catch (e) {
    error.value = e?.message ?? "上传失败";
  } finally {
    uploading.value = false;
  }
}

async function remove(id) {
  if (!confirm("确定删除该媒体？")) return;
  try {
    await adminDeleteMedia(id, token.value);
    items.value = items.value.filter((m) => m.id !== id);
    total.value = Math.max(0, total.value - 1);
  } catch (e) {
    error.value = e?.message ?? "删除失败";
  }
}

onMounted(load);
</script>

<template>
  <div>
    <AdminPageHead
      title="媒体库"
      lead="上传图片供文章、项目、关于页或天气自定义背景使用；删除时会自动解除天气背景关联。"
    >
      <template #actions>
        <label class="admin-btn admin-btn--primary admin-btn--upload">
          {{ uploading ? "上传中…" : "上传文件" }}
          <input type="file" hidden accept="image/*" @change="onFileChange" />
        </label>
      </template>
    </AdminPageHead>

    <AdminAlert v-if="error">{{ error }}</AdminAlert>

    <div class="admin-panel">
      <div class="admin-media-toolbar">
        <p>共 {{ total }} 个文件 · 点击缩略图可放大预览 · 单张 ≤ 30MB</p>
      </div>
      <AdminEmpty v-if="loading">加载中…</AdminEmpty>
      <AdminEmpty v-else-if="!items.length">暂无媒体，点击「上传文件」添加。</AdminEmpty>
      <div v-else class="admin-media-grid">
        <article v-for="item in items" :key="item.id" class="admin-media-card">
          <button
            type="button"
            class="admin-media-card__thumb"
            :class="{ 'admin-media-card__thumb--clickable': canPreview(item) }"
            :disabled="!canPreview(item)"
            :aria-label="canPreview(item) ? `放大预览 ${displayName(item)}` : undefined"
            @click="openPreview(item)"
          >
            <img
              v-if="item.mimeType?.startsWith('image/') && !brokenIds.has(item.id)"
              :src="mediaUrl(item.url)"
              :alt="displayName(item)"
              loading="lazy"
              @error="markBroken(item.id)"
            />
            <div v-else class="admin-media-card__thumb-fallback">
              <span v-if="brokenIds.has(item.id)">预览失败</span>
              <span v-else>{{ item.mimeType || "文件" }}</span>
            </div>
          </button>
          <div class="admin-media-card__body">
            <p class="admin-media-card__name" :title="displayName(item)">
              {{ displayName(item) }}
            </p>
            <button
              type="button"
              class="admin-btn admin-btn--danger admin-btn--sm"
              @click="remove(item.id)"
            >
              删除
            </button>
          </div>
        </article>
      </div>
    </div>

    <AdminImagePreviewModal
      :open="previewOpen"
      :src="previewSrc"
      :title="previewTitle"
      @close="closePreview"
    />
  </div>
</template>
