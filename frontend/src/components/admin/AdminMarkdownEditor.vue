<script setup>
import { ref, computed } from "vue";
import { renderMarkdown } from "@/lib/markdown";
import { mediaUrl } from "@/utils/mediaUrl";
import { useAdminMediaUpload } from "@/composables/useAdminMediaUpload";

const props = defineProps({
  modelValue: { type: String, default: "" },
  placeholder: { type: String, default: "在此编写 Markdown…" },
  minRows: { type: Number, default: 16 },
  getToken: { type: Function, required: true },
});

const emit = defineEmits(["update:modelValue"]);

const viewMode = ref("split");
const textareaRef = ref(null);
const fileInputRef = ref(null);
const { uploading, uploadError, uploadSuccess, upload } = useAdminMediaUpload(
  () => props.getToken(),
  "markdown-inline"
);

const previewHtml = computed(() => renderMarkdown(props.modelValue));

function update(value) {
  emit("update:modelValue", value);
}

function wrapSelection(before, after = before) {
  const el = textareaRef.value;
  if (!el) return;
  const start = el.selectionStart;
  const end = el.selectionEnd;
  const selected = props.modelValue.slice(start, end);
  const next =
    props.modelValue.slice(0, start) +
    before +
    selected +
    after +
    props.modelValue.slice(end);
  update(next);
  requestAnimationFrame(() => {
    el.focus();
    const cursor = start + before.length + selected.length + after.length;
    el.setSelectionRange(
      selected ? cursor : start + before.length,
      selected ? cursor : start + before.length
    );
  });
}

function insertLine(prefix) {
  const el = textareaRef.value;
  if (!el) return;
  const start = el.selectionStart;
  const lineStart = props.modelValue.lastIndexOf("\n", start - 1) + 1;
  const lineEnd = props.modelValue.indexOf("\n", start);
  const end = lineEnd === -1 ? props.modelValue.length : lineEnd;
  const line = props.modelValue.slice(lineStart, end);
  const stripped = line.replace(/^#+\s*/, "");
  const next =
    props.modelValue.slice(0, lineStart) +
    prefix +
    stripped +
    props.modelValue.slice(end);
  update(next);
}

function insertAtCursor(snippet) {
  const el = textareaRef.value;
  if (!el) return;
  const start = el.selectionStart;
  const next =
    props.modelValue.slice(0, start) + snippet + props.modelValue.slice(el.selectionEnd);
  update(next);
  requestAnimationFrame(() => {
    el.focus();
    const pos = start + snippet.length;
    el.setSelectionRange(pos, pos);
  });
}

async function onImageSelected(event) {
  const file = event.target.files?.[0];
  event.target.value = "";
  if (!file) return;
  try {
    const media = await upload(file);
    if (media?.url) {
      const alt = file.name.replace(/\.[^.]+$/, "");
      const src = media.url.startsWith("/") ? media.url : mediaUrl(media.url);
      insertAtCursor(`\n![${alt}](${src})\n`);
    }
  } catch {
    /* uploadError shown */
  }
}

</script>

<template>
  <div class="admin-md-editor">
    <div class="admin-md-editor__toolbar">
      <div class="admin-md-editor__tools">
        <button type="button" title="粗体" @click="wrapSelection('**')">B</button>
        <button type="button" title="斜体" @click="wrapSelection('_')">I</button>
        <button type="button" title="链接" @click="wrapSelection('[', '](https://)')">链</button>
        <button type="button" title="二级标题" @click="insertLine('## ')">H2</button>
        <button type="button" title="引用" @click="insertLine('> ')">引</button>
        <button type="button" title="代码" @click="wrapSelection('`')">码</button>
        <label class="admin-md-editor__upload" :class="{ 'is-busy': uploading }">
          {{ uploading ? "上传中…" : "插图" }}
          <input
            ref="fileInputRef"
            type="file"
            hidden
            accept="image/*"
            :disabled="uploading"
            @change="onImageSelected"
          />
        </label>
      </div>
      <div class="admin-md-editor__modes" role="tablist">
        <button
          type="button"
          :class="{ 'is-active': viewMode === 'edit' }"
          @click="viewMode = 'edit'"
        >
          编辑
        </button>
        <button
          type="button"
          :class="{ 'is-active': viewMode === 'split' }"
          @click="viewMode = 'split'"
        >
          分栏
        </button>
        <button
          type="button"
          :class="{ 'is-active': viewMode === 'preview' }"
          @click="viewMode = 'preview'"
        >
          预览
        </button>
      </div>
    </div>

    <p v-if="uploadError" class="admin-md-editor__error">{{ uploadError }}</p>
    <p v-else-if="uploadSuccess" class="admin-md-editor__ok">{{ uploadSuccess }}</p>

    <div
      class="admin-md-editor__panes"
      :class="`admin-md-editor__panes--${viewMode}`"
    >
      <div v-show="viewMode !== 'preview'" class="admin-md-editor__pane">
        <textarea
          ref="textareaRef"
          :value="modelValue"
          :rows="minRows"
          :placeholder="placeholder"
          spellcheck="false"
          @input="update($event.target.value)"
        />
      </div>
      <div v-show="viewMode !== 'edit'" class="admin-md-editor__pane admin-md-editor__preview">
        <div
          v-if="previewHtml"
          class="prose-html admin-md-editor__prose"
          v-html="previewHtml"
        />
        <p v-else class="admin-md-editor__empty">暂无内容，开始编写后即可预览。</p>
      </div>
    </div>
  </div>
</template>
