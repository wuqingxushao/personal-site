<script setup>
import { ref, watch } from "vue";
import { mediaUrl } from "@/utils/mediaUrl";
import { adminGetMedia } from "@/api/admin";
import {
  useAdminMediaUpload,
  resolveAuthToken,
} from "@/composables/useAdminMediaUpload";

const props = defineProps({
  modelValue: { type: [Number, String, null], default: null },
  previewUrl: { type: String, default: "" },
  getToken: { type: Function, required: true },
  label: { type: String, default: "封面图" },
  purpose: { type: String, default: "cover" },
  compact: { type: Boolean, default: false },
});

const emit = defineEmits(["update:modelValue", "update:previewUrl"]);

const localUrl = ref(props.previewUrl);
const { uploading, uploadError, upload } = useAdminMediaUpload(
  () => props.getToken(),
  () => props.purpose
);

watch(
  () => props.previewUrl,
  (url) => {
    if (url) localUrl.value = url;
  }
);

watch(
  () => props.modelValue,
  async (id) => {
    if (!id) {
      if (!props.previewUrl) localUrl.value = "";
      return;
    }
    if (props.previewUrl) {
      localUrl.value = props.previewUrl;
      return;
    }
    try {
      const res = await adminGetMedia(id, resolveAuthToken(props.getToken));
      if (res.data?.url) {
        localUrl.value = res.data.url;
        emit("update:previewUrl", res.data.url);
      }
    } catch {
      /* ignore */
    }
  },
  { immediate: true }
);

async function onFileChange(event) {
  const file = event.target.files?.[0];
  event.target.value = "";
  if (!file) return;
  try {
    const media = await upload(file);
    if (media?.id != null) {
      emit("update:modelValue", media.id);
      localUrl.value = media.url ?? "";
      emit("update:previewUrl", media.url ?? "");
    }
  } catch {
    /* uploadError */
  }
}

function clearCover() {
  emit("update:modelValue", null);
  localUrl.value = "";
  emit("update:previewUrl", "");
}
</script>

<template>
  <div class="admin-cover-field" :class="{ 'admin-cover-field--compact': compact }">
    <span class="admin-cover-field__label">{{ label }}</span>
    <div class="admin-cover-field__box">
      <div
        v-if="localUrl"
        class="admin-cover-field__preview"
        :style="{ backgroundImage: `url(${mediaUrl(localUrl)})` }"
      />
      <div v-else class="admin-cover-field__placeholder">未设置封面</div>
      <div class="admin-cover-field__actions">
        <label class="admin-btn admin-btn--ghost admin-btn--upload">
          {{ uploading ? "上传中…" : "上传图片" }}
          <input type="file" hidden accept="image/*" :disabled="uploading" @change="onFileChange" />
        </label>
        <button
          v-if="localUrl || modelValue"
          type="button"
          class="admin-btn admin-btn--ghost"
          @click="clearCover"
        >
          移除
        </button>
      </div>
    </div>
    <p v-if="uploadError" class="admin-cover-field__error">{{ uploadError }}</p>
  </div>
</template>
