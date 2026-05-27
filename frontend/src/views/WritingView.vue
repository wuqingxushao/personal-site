<script setup>
import { ref, computed, onMounted } from "vue";
import { fetchPosts } from "@/api/public";

const activeYear = ref("");
const activeTag = ref("");
const posts = ref([]);
const loadError = ref("");

const years = computed(() =>
  [...new Set(posts.value.map((p) => p.date.slice(0, 4)))].sort((a, b) =>
    b.localeCompare(a)
  )
);

const tags = computed(() => {
  const set = new Set();
  posts.value.forEach((p) => (p.tags ?? []).forEach((t) => set.add(t)));
  return [...set];
});

const featured = computed(() => posts.value.find((p) => p.featured));

const filtered = computed(() =>
  posts.value
    .filter((p) => !p.featured || activeYear.value || activeTag.value)
    .filter((p) => {
      if (activeYear.value && !p.date.startsWith(activeYear.value)) return false;
      if (activeTag.value && !(p.tags ?? []).includes(activeTag.value)) return false;
      return true;
    })
    .sort((a, b) => b.date.localeCompare(a.date))
);

function formatViews(n) {
  return n >= 1000 ? `${(n / 1000).toFixed(1)}k` : String(n);
}

onMounted(async () => {
  try {
    const res = await fetchPosts();
    posts.value = res.data ?? [];
  } catch (e) {
    loadError.value = e?.message ?? "加载失败";
  }
});
</script>

<template>
  <div class="page-inner">
    <div class="container writing-layout">
      <aside class="writing-sidebar">
        <h2 class="sidebar-label">年份</h2>
        <button
          type="button"
          class="sidebar-item"
          :class="{ 'is-active': !activeYear }"
          @click="activeYear = ''"
        >
          全部
        </button>
        <button
          v-for="y in years"
          :key="y"
          type="button"
          class="sidebar-item"
          :class="{ 'is-active': activeYear === y }"
          @click="activeYear = y"
        >
          {{ y }}
        </button>
        <h2 class="sidebar-label">标签</h2>
        <div class="tag-filters tag-filters--col">
          <button
            v-for="t in tags"
            :key="t"
            type="button"
            class="tag"
            :class="{ 'is-active': activeTag === t }"
            @click="activeTag = activeTag === t ? '' : t"
          >
            {{ t }}
          </button>
        </div>
      </aside>
      <div class="writing-main">
        <h1 class="page-title">日志</h1>
        <p v-if="loadError" style="color: #fca5a5">{{ loadError }}</p>
        <RouterLink
          v-if="featured && !activeYear && !activeTag"
          :to="`/writing/${featured.slug}`"
          class="featured-card"
        >
          <span class="featured-label">Featured</span>
          <h2>{{ featured.title }}</h2>
          <p>{{ featured.excerpt }}</p>
          <span class="list-meta">
            {{ featured.date }} · {{ featured.readingMinutes }} 分钟
          </span>
        </RouterLink>
        <RouterLink
          v-for="post in filtered"
          :key="post.slug"
          :to="`/writing/${post.slug}`"
          class="article-row"
        >
          <div>
            <h3>{{ post.title }}</h3>
            <p>{{ post.excerpt }}</p>
          </div>
          <div class="article-row__meta">
            <span>{{ post.date }}</span>
            <span>{{ post.readingMinutes }} 分钟</span>
            <span>{{ formatViews(post.viewCount) }} 浏览</span>
          </div>
        </RouterLink>
      </div>
    </div>
  </div>
</template>
