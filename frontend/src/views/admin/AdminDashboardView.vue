<script setup>
import { computed, onMounted, ref } from "vue";
import { RouterLink } from "vue-router";
import { storeToRefs } from "pinia";
import { useAuthStore } from "@/stores/auth";
import {
  adminListPosts,
  adminListProjects,
  adminListMessages,
  adminListMedia,
} from "@/api/admin";
import AdminPageHead from "@/components/admin/AdminPageHead.vue";
import AdminEmpty from "@/components/admin/AdminEmpty.vue";

const auth = useAuthStore();
const { token } = storeToRefs(auth);

const loading = ref(true);
const posts = ref([]);
const projects = ref([]);
const messages = ref([]);
const mediaCount = ref(0);

const stats = computed(() => {
  const publishedPosts = posts.value.filter((p) => p.status === "published").length;
  const publishedProjects = projects.value.filter((p) => p.status === "published").length;
  const unread = messages.value.filter((m) => m.status !== "read").length;
  return {
    posts: posts.value.length,
    publishedPosts,
    projects: projects.value.length,
    publishedProjects,
    unread,
    media: mediaCount.value,
  };
});

const recentPosts = computed(() =>
  [...posts.value]
    .sort((a, b) => String(b.updatedAt ?? b.publishedAt ?? "").localeCompare(String(a.updatedAt ?? a.publishedAt ?? "")))
    .slice(0, 5)
);

const recentMessages = computed(() =>
  [...messages.value]
    .sort((a, b) => String(b.createdAt ?? "").localeCompare(String(a.createdAt ?? "")))
    .slice(0, 4)
);

onMounted(async () => {
  loading.value = true;
  try {
    const [postRes, projectRes, msgRes, mediaRes] = await Promise.all([
      adminListPosts(token.value),
      adminListProjects(token.value),
      adminListMessages(token.value),
      adminListMedia({ page: 1, size: 1 }, token.value),
    ]);
    posts.value = postRes.data ?? [];
    projects.value = projectRes.data ?? [];
    messages.value = msgRes.data ?? [];
    mediaCount.value = mediaRes.meta?.total ?? (mediaRes.data?.length ?? 0);
  } catch {
    /* 概览页静默失败，各子页会单独提示 */
  } finally {
    loading.value = false;
  }
});

function postStatusLabel(p) {
  return p.status === "published" ? "已发布" : "草稿";
}
</script>

<template>
  <div>
    <AdminPageHead
      title="概览"
      lead="站点内容、收件箱与媒体的一站式控制台。访客端通过公开 API 读取已发布内容。"
    />

    <div v-if="loading" class="admin-panel admin-panel--padded">
      <AdminEmpty compact>加载统计数据…</AdminEmpty>
    </div>

    <template v-else>
      <div class="admin-stats">
        <RouterLink class="admin-stat" to="/admin/posts">
          <p class="admin-stat__label">文章</p>
          <p class="admin-stat__value">{{ stats.posts }}</p>
          <p class="admin-stat__hint">{{ stats.publishedPosts }} 篇已发布</p>
        </RouterLink>
        <RouterLink class="admin-stat" to="/admin/projects">
          <p class="admin-stat__label">项目</p>
          <p class="admin-stat__value">{{ stats.projects }}</p>
          <p class="admin-stat__hint">{{ stats.publishedProjects }} 个已发布</p>
        </RouterLink>
        <RouterLink class="admin-stat" to="/admin/messages">
          <p class="admin-stat__label">未读留言</p>
          <p class="admin-stat__value">{{ stats.unread }}</p>
          <p class="admin-stat__hint">联系表单收件箱</p>
        </RouterLink>
        <RouterLink class="admin-stat" to="/admin/media">
          <p class="admin-stat__label">媒体</p>
          <p class="admin-stat__value">{{ stats.media }}</p>
          <p class="admin-stat__hint">已上传资源</p>
        </RouterLink>
      </div>

      <div class="admin-quick-grid">
        <RouterLink class="admin-quick-card" to="/admin/posts">
          <h2>文章</h2>
          <p>撰写日志、发布思考与技术复盘。</p>
          <span class="admin-quick-card__link">管理文章 →</span>
        </RouterLink>
        <RouterLink class="admin-quick-card" to="/admin/projects">
          <h2>项目</h2>
          <p>维护作品与实验室条目，控制发布状态。</p>
          <span class="admin-quick-card__link">管理项目 →</span>
        </RouterLink>
        <RouterLink class="admin-quick-card" to="/admin/messages">
          <h2>留言</h2>
          <p>查看联系表单，标记已读与跟进回复。</p>
          <span class="admin-quick-card__link">查看留言 →</span>
        </RouterLink>
      </div>

      <div class="admin-split">
        <section class="admin-panel">
          <h2 class="admin-panel__title">最近文章</h2>
          <AdminEmpty v-if="!recentPosts.length" compact>暂无文章</AdminEmpty>
          <ul v-else class="admin-recent-list">
            <li v-for="post in recentPosts" :key="post.id">
              <RouterLink :to="`/admin/posts/${post.id}`">
                <span>{{ post.title }}</span>
                <span>{{ postStatusLabel(post) }}</span>
              </RouterLink>
            </li>
          </ul>
        </section>

        <section class="admin-panel">
          <h2 class="admin-panel__title">最新留言</h2>
          <AdminEmpty v-if="!recentMessages.length" compact>暂无留言</AdminEmpty>
          <ul v-else class="admin-recent-list">
            <li v-for="msg in recentMessages" :key="msg.id">
              <RouterLink to="/admin/messages">
                <span>{{ msg.subject || msg.name }}</span>
                <span>{{ msg.status === "read" ? "已读" : "未读" }}</span>
              </RouterLink>
            </li>
          </ul>
        </section>
      </div>
    </template>
  </div>
</template>
