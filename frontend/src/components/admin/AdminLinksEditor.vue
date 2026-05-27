<script setup>
import { ref, watch } from "vue";

const props = defineProps({
  modelValue: { type: Object, default: () => ({}) },
});

const emit = defineEmits(["update:modelValue"]);

function newRow(key = "", value = "") {
  return { id: crypto.randomUUID(), key, value };
}

function fromObject(links) {
  if (!links || typeof links !== "object" || Array.isArray(links)) {
    return [newRow()];
  }
  const entries = Object.entries(links);
  if (!entries.length) return [newRow()];
  return entries.map(([key, value]) => newRow(key, String(value ?? "")));
}

function toObject(rows) {
  const out = {};
  for (const row of rows) {
    const key = row.key?.trim();
    if (!key) continue;
    out[key] = row.value?.trim() ?? "";
  }
  return out;
}

function serializeObject(obj) {
  return JSON.stringify(obj ?? {});
}

const rows = ref(fromObject(props.modelValue));

function emitIfChanged() {
  const next = toObject(rows.value);
  if (serializeObject(next) === serializeObject(props.modelValue)) {
    return;
  }
  emit("update:modelValue", next);
}

watch(
  () => props.modelValue,
  (links) => {
    const current = toObject(rows.value);
    if (serializeObject(links) === serializeObject(current)) {
      return;
    }
    rows.value = fromObject(links);
  },
  { deep: true }
);

watch(rows, () => emitIfChanged(), { deep: true });

function addRow() {
  rows.value = [...rows.value, newRow()];
}

function removeRow(id) {
  const next = rows.value.filter((r) => r.id !== id);
  rows.value = next.length ? next : [newRow()];
}
</script>

<template>
  <div class="admin-links-editor">
    <p class="admin-form-hint">键为展示名称（如 GitHub、Demo），值为完整 URL。</p>
    <div v-for="row in rows" :key="row.id" class="admin-links-editor__row">
      <input v-model="row.key" placeholder="名称" />
      <input v-model="row.value" type="url" placeholder="https://…" />
      <button type="button" class="admin-btn admin-btn--ghost" @click="removeRow(row.id)">
        删
      </button>
    </div>
    <button type="button" class="admin-btn admin-btn--ghost" @click="addRow">+ 添加链接</button>
  </div>
</template>
