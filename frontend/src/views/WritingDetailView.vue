<script setup>
import { computed, onMounted } from "vue";
import { useRoute } from "vue-router";
import { posts } from "@/data/mock";

const route = useRoute();

const post = computed(() => posts.find((p) => p.slug === route.params.slug));

const related = computed(() => {
  if (!post.value) return [];
  return posts
    .filter((p) => p.slug !== post.value.slug && p.tags.some((t) => post.value.tags.includes(t)))
    .slice(0, 3);
});

onMounted(() => {
  if (post.value) post.value.viewCount += 1;
});

function copyLink() {
  navigator.clipboard?.writeText(window.location.href);
}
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
        <p>{{ post.excerpt }}</p>
        <p>
          正文占位：后续由 Markdown 渲染或 API 接入。此处为前端 MVP 演示排版——行高、宽度与代码块样式将随内容源一并完善。
        </p>
        <h2>小节示例</h2>
        <p>玻璃拟态暗色阅读体验，衬线标题与无衬线正文组合。</p>
        <pre><code>const weather = useWeatherStore()
weather.init()</code></pre>
      </article>
      <div class="article-actions">
        <button type="button" class="btn-explore btn-explore--sm" @click="copyLink">
          复制链接
        </button>
      </div>
      <section v-if="related.length" class="related">
        <h2>相关文章</h2>
        <RouterLink v-for="r in related" :key="r.slug" :to="`/writing/${r.slug}`" class="article-row">
          <div>
            <h3>{{ r.title }}</h3>
            <p class="list-meta">{{ r.date }}</p>
          </div>
        </RouterLink>
      </section>
    </div>
  </div>
  <div v-else class="page-inner container">
    <p>文章不存在</p>
    <RouterLink to="/writing">返回日志</RouterLink>
  </div>
</template>
