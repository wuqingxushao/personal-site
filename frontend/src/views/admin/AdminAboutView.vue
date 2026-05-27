<script setup>
import { ref, onMounted } from "vue";
import { storeToRefs } from "pinia";
import { useAuthStore } from "@/stores/auth";
import { adminGetAbout, adminUpdateAbout } from "@/api/admin";
import AdminPageHead from "@/components/admin/AdminPageHead.vue";
import AdminAlert from "@/components/admin/AdminAlert.vue";
import AdminCoverImageField from "@/components/admin/AdminCoverImageField.vue";

const auth = useAuthStore();
const { token } = storeToRefs(auth);

const form = ref({
  bio: "",
  resumeUrl: "",
  avatarMediaId: null,
  timeline: [],
  skills: [],
});
const error = ref("");
const saved = ref(false);
const saving = ref(false);

function addTimeline() {
  form.value.timeline.push({
    title: "",
    kind: "work",
    startLabel: "",
    endLabel: "",
    sortOrder: form.value.timeline.length + 1,
  });
}

function removeTimeline(index) {
  form.value.timeline = form.value.timeline.filter((_, i) => i !== index);
}

function addSkillGroup() {
  form.value.skills.push({ category: "", sortOrder: form.value.skills.length + 1, items: [] });
}

function removeSkillGroup(index) {
  form.value.skills = form.value.skills.filter((_, i) => i !== index);
}

function addSkillItem(groupIndex) {
  const group = form.value.skills[groupIndex];
  group.items.push({ name: "", sortOrder: group.items.length + 1 });
}

function removeSkillItem(groupIndex, itemIndex) {
  form.value.skills[groupIndex].items = form.value.skills[groupIndex].items.filter(
    (_, i) => i !== itemIndex
  );
}

async function load() {
  error.value = "";
  try {
    const res = await adminGetAbout(token.value);
    const data = res.data ?? {};
    form.value = {
      bio: data.bio ?? "",
      resumeUrl: data.resumeUrl ?? "",
      avatarMediaId: data.avatarMediaId ?? null,
      timeline: (data.timeline ?? []).map((t) => ({ ...t })),
      skills: (data.skills ?? []).map((g) => ({
        category: g.category ?? "",
        sortOrder: g.sortOrder ?? 0,
        items: (g.items ?? []).map((item) =>
          typeof item === "string" ? { name: item, sortOrder: 0 } : { ...item }
        ),
      })),
    };
  } catch (e) {
    error.value = e?.message ?? "加载失败";
  }
}

async function save() {
  error.value = "";
  saved.value = false;
  saving.value = true;
  try {
    const skills = form.value.skills.map((group, gi) => ({
      category: group.category.trim(),
      sortOrder: group.sortOrder || gi + 1,
      items: group.items
        .map((item, ii) => ({
          name: typeof item === "string" ? item.trim() : String(item.name ?? "").trim(),
          sortOrder: item.sortOrder || ii + 1,
        }))
        .filter((item) => item.name),
    })).filter((g) => g.category);

    await adminUpdateAbout(
      {
        bio: form.value.bio,
        resumeUrl: form.value.resumeUrl,
        avatarMediaId: form.value.avatarMediaId,
        timeline: form.value.timeline.filter((t) => t.title?.trim()),
        skills,
      },
      token.value
    );
    saved.value = true;
  } catch (e) {
    error.value = e?.message ?? "保存失败";
  } finally {
    saving.value = false;
  }
}

onMounted(load);
</script>

<template>
  <div>
    <AdminPageHead title="关于页" lead="简介、简历、头像、时间线与技能，均保存在 MySQL。" />

    <AdminAlert v-if="error">{{ error }}</AdminAlert>
    <AdminAlert v-if="saved" type="ok">已保存</AdminAlert>

    <form class="admin-panel admin-form" @submit.prevent="save">
      <div class="admin-form-section">
        <h3 class="admin-form-section__title">个人简介</h3>
        <label>
          简介
          <textarea v-model="form.bio" rows="6" />
        </label>
        <label>
          简历链接
          <input v-model="form.resumeUrl" type="url" placeholder="https://" />
        </label>
        <AdminCoverImageField
          v-model="form.avatarMediaId"
          :get-token="() => token"
          label="头像"
          purpose="about-avatar"
        />
      </div>

      <div class="admin-form-section">
        <div class="admin-form-section__head">
          <h3 class="admin-form-section__title">时间线</h3>
          <button type="button" class="admin-btn" @click="addTimeline">添加</button>
        </div>
        <div v-for="(item, index) in form.timeline" :key="index" class="admin-repeat-block">
          <input v-model="item.title" placeholder="标题" />
          <input v-model="item.kind" placeholder="类型 work/edu" />
          <input v-model="item.startLabel" placeholder="开始" />
          <input v-model="item.endLabel" placeholder="结束（可空）" />
          <button type="button" class="admin-btn" @click="removeTimeline(index)">删除</button>
        </div>
      </div>

      <div class="admin-form-section">
        <div class="admin-form-section__head">
          <h3 class="admin-form-section__title">技能分组</h3>
          <button type="button" class="admin-btn" @click="addSkillGroup">添加分组</button>
        </div>
        <div v-for="(group, gi) in form.skills" :key="gi" class="admin-repeat-block admin-repeat-block--stack">
          <input v-model="group.category" placeholder="分组名，如 前端" />
          <div v-for="(item, ii) in group.items" :key="ii" class="admin-inline-fields">
            <input v-model="item.name" placeholder="技能名" />
            <button type="button" class="admin-btn" @click="removeSkillItem(gi, ii)">删除</button>
          </div>
          <button type="button" class="admin-btn" @click="addSkillItem(gi)">添加技能</button>
          <button type="button" class="admin-btn" @click="removeSkillGroup(gi)">删除分组</button>
        </div>
      </div>

      <div class="admin-form-footer">
        <button type="submit" class="admin-btn admin-btn--primary" :disabled="saving">
          {{ saving ? "保存中…" : "保存" }}
        </button>
      </div>
    </form>
  </div>
</template>

<style scoped>
.admin-form-section__head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  margin-bottom: 0.75rem;
}
.admin-repeat-block {
  display: grid;
  grid-template-columns: repeat(4, 1fr) auto;
  gap: 0.5rem;
  margin-bottom: 0.75rem;
}
.admin-repeat-block--stack {
  grid-template-columns: 1fr;
  padding: 0.75rem;
  border: 1px solid var(--glass-border, rgba(255, 255, 255, 0.1));
  border-radius: 8px;
}
.admin-inline-fields {
  display: grid;
  grid-template-columns: 1fr auto;
  gap: 0.5rem;
}
</style>
