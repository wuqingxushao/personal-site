<script setup>
import { ref, onMounted } from "vue";
import { storeToRefs } from "pinia";
import { useAuthStore } from "@/stores/auth";
import { adminListPosts, adminDeletePost } from "@/api/admin";
import AdminPageHead from "@/components/admin/AdminPageHead.vue";
import AdminAlert from "@/components/admin/AdminAlert.vue";
import AdminEmpty from "@/components/admin/AdminEmpty.vue";

const auth = useAuthStore();
const { token } = storeToRefs(auth);

const posts = ref([]);
const loading = ref(true);
const error = ref("");

async function load() {
  loading.value = true;
  error.value = "";
  try {
    const res = await adminListPosts(token.value);
    posts.value = res.data ?? [];
  } catch (e) {
    error.value = e?.message ?? "加载失败";
  } finally {
    loading.value = false;
  }
}

async function remove(id) {
  if (!confirm("确定删除这篇文章？")) return;
  try {
    await adminDeletePost(id, token.value);
    posts.value = posts.value.filter((p) => p.id !== id);
  } catch (e) {
    error.value = e?.message ?? "删除失败";
  }
}

onMounted(load);
</script>

<template>
  <div>
    <AdminPageHead title="文章" lead="管理日志内容，控制发布与精选状态。">
      <template #actions>
        <RouterLink class="admin-btn admin-btn--primary" to="/admin/posts/new">新建</RouterLink>
      </template>
    </AdminPageHead>

    <AdminAlert v-if="error">{{ error }}</AdminAlert>

    <div class="admin-panel">
      <AdminEmpty v-if="loading">加载中…</AdminEmpty>
      <AdminEmpty v-else-if="!posts.length">暂无文章，点击「新建」开始撰写。</AdminEmpty>
      <table v-else class="admin-table">
        <thead>
          <tr>
            <th>标题</th>
            <th class="col-slug">Slug</th>
            <th>状态</th>
            <th>浏览</th>
            <th />
          </tr>
        </thead>
        <tbody>
          <tr v-for="post in posts" :key="post.id">
            <td>
              <div class="admin-table__title">{{ post.title }}</div>
            </td>
            <td class="col-slug">
              <span class="admin-table__meta">{{ post.slug }}</span>
            </td>
            <td>
              <span
                class="admin-badge"
                :class="post.status === 'published' ? 'admin-badge--published' : 'admin-badge--draft'"
              >
                {{ post.status === "published" ? "已发布" : "草稿" }}
              </span>
            </td>
            <td>{{ post.viewCount ?? 0 }}</td>
            <td>
              <div class="admin-actions-inline">
                <RouterLink class="admin-btn admin-btn--sm" :to="`/admin/posts/${post.id}`">编辑</RouterLink>
                <button type="button" class="admin-btn admin-btn--sm admin-btn--danger" @click="remove(post.id)">
                  删除
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>
