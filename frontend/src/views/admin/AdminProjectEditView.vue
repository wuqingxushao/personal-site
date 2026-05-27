<script setup>
import { ref, computed, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { storeToRefs } from "pinia";
import { useAuthStore } from "@/stores/auth";
import {
  adminGetProject,
  adminCreateProject,
  adminUpdateProject,
} from "@/api/admin";
import { mediaUrl } from "@/utils/mediaUrl";
import { slugify } from "@/utils/slugify";
import AdminPageHead from "@/components/admin/AdminPageHead.vue";
import AdminAlert from "@/components/admin/AdminAlert.vue";
import AdminCoverImageField from "@/components/admin/AdminCoverImageField.vue";
import AdminProjectSectionsEditor from "@/components/admin/AdminProjectSectionsEditor.vue";
import AdminLinksEditor from "@/components/admin/AdminLinksEditor.vue";

const route = useRoute();
const router = useRouter();
const auth = useAuthStore();
const { token } = storeToRefs(auth);

const isNew = computed(() => route.params.id === "new");
const slugTouched = ref(false);
const showPreview = ref(false);
const error = ref("");
const saved = ref(false);
const saving = ref(false);

const form = ref({
  slug: "",
  type: "work",
  title: "",
  summary: "",
  role: "",
  year: new Date().getFullYear(),
  sortOrder: 0,
  body: {},
  links: {},
  coverMediaId: null,
  coverUrl: "",
  featured: false,
  published: false,
  tagsText: "",
});

const previewSections = computed(() => {
  const body = form.value.body;
  if (!body || typeof body !== "object") return [];
  return Object.entries(body)
    .filter(([title]) => title?.trim())
    .map(([title, content]) => ({ title, content: String(content) }));
});

function parseBodyJson(raw) {
  if (raw == null || raw === "") return {};
  if (typeof raw === "object" && !Array.isArray(raw)) return raw;
  try {
    return JSON.parse(String(raw));
  } catch {
    return {};
  }
}

function parseLinksJson(raw) {
  if (raw == null || raw === "") return {};
  if (typeof raw === "object" && !Array.isArray(raw)) return raw;
  try {
    return JSON.parse(String(raw));
  } catch {
    return {};
  }
}

function suggestSlug() {
  form.value.slug = slugify(form.value.title);
}

function mapEntity(p) {
  form.value = {
    slug: p.slug ?? "",
    type: p.type ?? "work",
    title: p.title ?? "",
    summary: p.summary ?? "",
    role: p.role ?? "",
    year: p.year ?? new Date().getFullYear(),
    sortOrder: p.sortOrder ?? 0,
    body: parseBodyJson(p.bodyJson ?? p.body),
    links: parseLinksJson(p.linksJson ?? p.links),
    coverMediaId: p.coverMediaId ?? null,
    coverUrl: "",
    featured: p.featured === 1,
    published: p.status === "published",
    tagsText: Array.isArray(p.tags) ? p.tags.join(", ") : "",
  };
  slugTouched.value = true;
}

async function load() {
  if (isNew.value) return;
  error.value = "";
  try {
    const res = await adminGetProject(route.params.id, token.value);
    mapEntity(res.data);
  } catch (e) {
    error.value = e?.message ?? "加载失败";
  }
}

async function save() {
  error.value = "";
  saved.value = false;
  saving.value = true;
  try {
    const body = {
      slug: form.value.slug.trim(),
      type: form.value.type,
      title: form.value.title.trim(),
      summary: form.value.summary,
      role: form.value.role,
      year: Number(form.value.year),
      sortOrder: Number(form.value.sortOrder) || 0,
      body: form.value.body,
      links: form.value.links,
      coverMediaId: form.value.coverMediaId,
      featured: form.value.featured,
      published: form.value.published,
      tags: form.value.tagsText
        .split(/[,，]/)
        .map((t) => t.trim())
        .filter(Boolean),
    };
    if (isNew.value) {
      const res = await adminCreateProject(body, token.value);
      router.replace(`/admin/projects/${res.data.id}`);
    } else {
      await adminUpdateProject(route.params.id, body, token.value);
      saved.value = true;
    }
  } catch (e) {
    error.value = e?.message ?? "保存失败";
  } finally {
    saving.value = false;
  }
}

onMounted(load);
</script>

<template>
  <div class="admin-editor-page admin-editor-page--project">
    <AdminPageHead
      :title="isNew ? '新建项目' : '编辑项目'"
      lead="章节正文、封面与外链；保存后访客详情页即时更新。"
    >
      <template #actions>
        <button
          type="button"
          class="admin-btn admin-btn--ghost"
          @click="showPreview = !showPreview"
        >
          {{ showPreview ? "隐藏预览" : "预览" }}
        </button>
        <button
          type="button"
          class="admin-btn admin-btn--primary"
          :disabled="saving"
          @click="save"
        >
          {{ saving ? "保存中…" : "保存" }}
        </button>
        <RouterLink class="admin-btn admin-btn--ghost" to="/admin/projects">返回</RouterLink>
      </template>
    </AdminPageHead>

    <AdminAlert v-if="error">{{ error }}</AdminAlert>
    <AdminAlert v-if="saved" type="ok">已保存</AdminAlert>

    <form class="admin-editor-stack" @submit.prevent="save">
      <section class="admin-panel admin-editor-meta admin-editor-meta--project">
        <div class="admin-editor-meta__grid">
          <label class="admin-editor-meta__title-field">
            <span>标题</span>
            <input
              v-model="form.title"
              required
              placeholder="项目名称"
              @input="!slugTouched && isNew && suggestSlug()"
            />
          </label>
          <label>
            <span>Slug</span>
            <div class="admin-input-with-action">
              <input
                v-model="form.slug"
                required
                autocomplete="off"
                @input="slugTouched = true"
              />
              <button type="button" class="admin-btn admin-btn--ghost" @click="suggestSlug">
                生成
              </button>
            </div>
          </label>
          <label>
            <span>类型</span>
            <select v-model="form.type">
              <option value="work">作品 work</option>
              <option value="lab">实验 lab</option>
            </select>
          </label>
          <label>
            <span>角色</span>
            <input v-model="form.role" placeholder="如：设计 / 开发" />
          </label>
          <label>
            <span>年份</span>
            <input v-model.number="form.year" type="number" />
          </label>
          <label>
            <span>排序</span>
            <input v-model.number="form.sortOrder" type="number" />
          </label>
          <label class="admin-editor-meta__excerpt admin-editor-meta__excerpt--wide">
            <span>摘要</span>
            <textarea v-model="form.summary" rows="2" placeholder="列表卡片上的简短说明" />
          </label>
          <label class="admin-editor-meta__excerpt admin-editor-meta__excerpt--wide">
            <span>标签</span>
            <input v-model="form.tagsText" placeholder="逗号分隔，如 Vue, Spring Boot" />
          </label>
        </div>

        <div class="admin-editor-meta__side">
          <AdminCoverImageField
            v-model="form.coverMediaId"
            v-model:preview-url="form.coverUrl"
            compact
            purpose="project-cover"
            :get-token="() => token"
          />
          <div class="admin-editor-meta__actions admin-editor-meta__actions--stack">
            <label class="admin-editor-meta__check">
              <input v-model="form.featured" type="checkbox" />
              精选
            </label>
            <label class="admin-editor-meta__check">
              <input v-model="form.published" type="checkbox" />
              发布
            </label>
          </div>
        </div>
      </section>

      <div class="admin-editor-columns">
        <section class="admin-panel admin-panel--section">
          <h3 class="admin-panel__heading">作品章节</h3>
          <p class="admin-form-hint">每节 = 详情页一个小标题 + 一段正文。</p>
          <AdminProjectSectionsEditor v-model="form.body" />
        </section>

        <section class="admin-panel admin-panel--section">
          <h3 class="admin-panel__heading">相关链接</h3>
          <AdminLinksEditor v-model="form.links" />
        </section>
      </div>

      <section v-if="showPreview" class="admin-panel admin-preview-card admin-preview-card--project">
        <h3 class="admin-panel__heading">访客预览</h3>
        <h4 class="admin-preview-card__title">{{ form.title || "未命名项目" }}</h4>
        <p class="admin-preview-card__meta">{{ form.year }} · {{ form.role || "角色" }}</p>
        <div
          v-if="form.coverUrl"
          class="admin-preview-card__cover"
          :style="{ backgroundImage: `url(${mediaUrl(form.coverUrl)})` }"
        />
        <div v-else class="admin-preview-card__cover admin-preview-card__cover--empty" />
        <article class="case-study admin-preview-card__case">
          <template v-if="previewSections.length">
            <template v-for="section in previewSections" :key="section.title">
              <h2>{{ section.title }}</h2>
              <p>{{ section.content }}</p>
            </template>
          </template>
          <template v-else>
            <h2>概述</h2>
            <p>{{ form.summary || "暂无摘要" }}</p>
          </template>
        </article>
      </section>
    </form>
  </div>
</template>
