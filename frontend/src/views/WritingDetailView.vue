<script setup>
import { ref, computed, watch } from "vue";
import { useRoute } from "vue-router";
import { fetchPost, fetchPosts, recordPostView } from "@/api/public";

const route = useRoute();

const post = ref(null);
const related = ref([]);
const loadError = ref("");

async function loadPost() {
  loadError.value = "";
  post.value = null;
  try {
    const slug = route.params.slug;
    const [detailRes, listRes] = await Promise.all([
      fetchPost(slug),
      fetchPosts(),
    ]);
    post.value = detailRes.data;
    const list = listRes.data ?? [];
    related.value = list
      .filter(
        (p) =>
          p.slug !== slug &&
          (p.tags ?? []).some((t) => (post.value.tags ?? []).includes(t))
      )
      .slice(0, 3);
    recordPostView(slug).catch(() => {});
  } catch (e) {
    loadError.value = e?.message ?? "加载失败";
  }
}

function copyLink() {
  navigator.clipboard?.writeText(window.location.href);
}

watch(() => route.params.slug, loadPost, { immediate: true });
</script>

<template>
  <div v-if="post" class="page-inner">
    <div class="container container--narrow">
      <RouterLink class="back-link" to="/writing">← 全部日志</RouterLink>
      <h1 class="page-title page-title--article">{{ post.title }}</h1>
      <p class="detail-meta">
        {{ post.date }} · 阅读 {{ post.readingMinutes }} 分钟 ·
        {{ post.viewCount }} 次浏览
      </p>
      <article class="prose">
        <div
          v-if="post.contentHtml"
          class="prose-html"
          v-html="post.contentHtml"
        />
        <template v-else>
          <p>{{ post.excerpt }}</p>
          <pre v-if="post.contentMd"><code>{{ post.contentMd }}</code></pre>
        </template>
      </article>
      <div class="article-actions">
        <button type="button" class="btn-explore btn-explore--sm" @click="copyLink">
          复制链接
        </button>
      </div>
      <section v-if="related.length" class="related">
        <h2>相关文章</h2>
        <RouterLink
          v-for="r in related"
          :key="r.slug"
          :to="`/writing/${r.slug}`"
          class="article-row"
        >
          <div>
            <h3>{{ r.title }}</h3>
            <p class="list-meta">{{ r.date }}</p>
          </div>
        </RouterLink>
      </section>
    </div>
  </div>
  <div v-else-if="loadError" class="page-inner container">
    <p>{{ loadError }}</p>
    <RouterLink to="/writing">返回日志</RouterLink>
  </div>
  <div v-else class="page-inner container">
    <p>加载中…</p>
  </div>
</template>
