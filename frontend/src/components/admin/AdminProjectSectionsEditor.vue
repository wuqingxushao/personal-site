<script setup>
import { ref, watch } from "vue";

const props = defineProps({
  modelValue: { type: Object, default: () => ({}) },
});

const emit = defineEmits(["update:modelValue"]);

function newSection(title = "", content = "") {
  return { id: crypto.randomUUID(), title, content };
}

function fromObject(body) {
  if (!body || typeof body !== "object" || Array.isArray(body)) {
    return [newSection()];
  }
  const entries = Object.entries(body);
  if (!entries.length) return [newSection()];
  return entries.map(([title, content]) => newSection(title, String(content ?? "")));
}

function toObject(sections) {
  const out = {};
  for (const s of sections) {
    const title = s.title?.trim();
    if (!title) continue;
    out[title] = s.content ?? "";
  }
  return out;
}

function serializeObject(obj) {
  return JSON.stringify(obj ?? {});
}

const sections = ref(fromObject(props.modelValue));

function emitIfChanged() {
  const next = toObject(sections.value);
  if (serializeObject(next) === serializeObject(props.modelValue)) {
    return;
  }
  emit("update:modelValue", next);
}

watch(
  () => props.modelValue,
  (body) => {
    const current = toObject(sections.value);
    if (serializeObject(body) === serializeObject(current)) {
      return;
    }
    sections.value = fromObject(body);
  },
  { deep: true }
);

watch(sections, () => emitIfChanged(), { deep: true });

function addSection() {
  sections.value = [...sections.value, newSection()];
}

function removeSection(id) {
  const next = sections.value.filter((s) => s.id !== id);
  sections.value = next.length ? next : [newSection()];
}

function moveSection(id, delta) {
  const idx = sections.value.findIndex((s) => s.id === id);
  const target = idx + delta;
  if (idx < 0 || target < 0 || target >= sections.value.length) return;
  const copy = [...sections.value];
  const [item] = copy.splice(idx, 1);
  copy.splice(target, 0, item);
  sections.value = copy;
}
</script>

<template>
  <div class="admin-sections-editor">
    <div
      v-for="(section, index) in sections"
      :key="section.id"
      class="admin-sections-editor__card"
    >
      <div class="admin-sections-editor__head">
        <span class="admin-sections-editor__index">章节 {{ index + 1 }}</span>
        <div class="admin-sections-editor__move">
          <button type="button" :disabled="index === 0" @click="moveSection(section.id, -1)">
            ↑
          </button>
          <button
            type="button"
            :disabled="index === sections.length - 1"
            @click="moveSection(section.id, 1)"
          >
            ↓
          </button>
          <button type="button" class="admin-sections-editor__remove" @click="removeSection(section.id)">
            删除
          </button>
        </div>
      </div>
      <label>
        标题
        <input v-model="section.title" placeholder="例如：问题 / 过程 / 结果" />
      </label>
      <label>
        正文
        <textarea v-model="section.content" rows="4" placeholder="该章节的段落内容" />
      </label>
    </div>
    <button type="button" class="admin-btn admin-btn--ghost" @click="addSection">
      + 添加章节
    </button>
  </div>
</template>
