<script setup>
import { ref, computed, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { storeToRefs } from "pinia";
import { useAuthStore } from "@/stores/auth";
import { adminGetPost, adminCreatePost, adminUpdatePost } from "@/api/admin";
import { renderMarkdown } from "@/lib/markdown";
import { slugify } from "@/utils/slugify";
import AdminPageHead from "@/components/admin/AdminPageHead.vue";
import AdminAlert from "@/components/admin/AdminAlert.vue";
import AdminMarkdownEditor from "@/components/admin/AdminMarkdownEditor.vue";

const route = useRoute();
const router = useRouter();
const auth = useAuthStore();
const { token } = storeToRefs(auth);

const isNew = computed(() => route.params.id === "new");
const slugTouched = ref(false);
const error = ref("");
const saved = ref(false);
const saving = ref(false);

const form = ref({
  slug: "",
  title: "",
  excerpt: "",
  contentMd: "",
  featured: false,
  published: false,
  tagsText: "",
});

function suggestSlug() {
  form.value.slug = slugify(form.value.title);
}

async function load() {
  if (isNew.value) return;
  error.value = "";
  try {
    const res = await adminGetPost(route.params.id, token.value);
    const p = res.data;
    form.value = {
      slug: p.slug ?? "",
      title: p.title ?? "",
      excerpt: p.excerpt ?? "",
      contentMd: p.contentMd ?? "",
      featured: p.featured === 1,
      published: p.status === "published",
      tagsText: Array.isArray(p.tags) ? p.tags.join(", ") : "",
    };
    slugTouched.value = true;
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
      title: form.value.title.trim(),
      excerpt: form.value.excerpt,
      contentMd: form.value.contentMd,
      contentHtml: renderMarkdown(form.value.contentMd),
      featured: form.value.featured,
      published: form.value.published,
      tags: form.value.tagsText
        .split(/[,，]/)
        .map((t) => t.trim())
        .filter(Boolean),
    };
    if (isNew.value) {
      const res = await adminCreatePost(body, token.value);
      router.replace(`/admin/posts/${res.data.id}`);
    } else {
      await adminUpdatePost(route.params.id, body, token.value);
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
  <div class="admin-editor-page">
    <AdminPageHead
      :title="isNew ? '新建文章' : '编辑文章'"
      lead="编写 Markdown、上传插图；保存后自动生成访客端 HTML。"
    >
      <template #actions>
        <button
          type="button"
          class="admin-btn admin-btn--primary"
          :disabled="saving"
          @click="save"
        >
          {{ saving ? "保存中…" : "保存" }}
        </button>
        <RouterLink class="admin-btn admin-btn--ghost" to="/admin/posts">返回</RouterLink>
      </template>
    </AdminPageHead>

    <AdminAlert v-if="error">{{ error }}</AdminAlert>
    <AdminAlert v-if="saved" type="ok">已保存</AdminAlert>

    <form class="admin-editor-stack" @submit.prevent="save">
      <section class="admin-panel admin-editor-meta">
        <div class="admin-editor-meta__fields">
          <label class="admin-editor-meta__title-field">
            <span>标题</span>
            <input
              v-model="form.title"
              required
              placeholder="文章标题"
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
                placeholder="url-slug"
                @input="slugTouched = true"
              />
              <button type="button" class="admin-btn admin-btn--ghost" @click="suggestSlug">
                生成
              </button>
            </div>
          </label>
          <label class="admin-editor-meta__excerpt">
            <span>摘要</span>
            <textarea v-model="form.excerpt" rows="2" placeholder="列表与 SEO 用简短摘要" />
          </label>
          <label>
            <span>标签</span>
            <input v-model="form.tagsText" placeholder="逗号分隔" />
          </label>
        </div>
        <div class="admin-editor-meta__actions">
          <label class="admin-editor-meta__check">
            <input v-model="form.featured" type="checkbox" />
            精选
          </label>
          <label class="admin-editor-meta__check">
            <input v-model="form.published" type="checkbox" />
            发布
          </label>
        </div>
      </section>

      <section class="admin-panel admin-panel--flush">
        <AdminMarkdownEditor
          v-model="form.contentMd"
          :get-token="() => token"
          placeholder="正文支持 Markdown；点击「插图」上传图片并自动插入。"
        />
      </section>
    </form>
  </div>
</template>
