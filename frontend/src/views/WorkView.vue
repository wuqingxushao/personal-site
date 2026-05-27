<script setup>
import { ref, computed, onMounted } from "vue";
import { fetchProjects } from "@/api/public";

const query = ref("");
const activeTag = ref("");
const projects = ref([]);
const loadError = ref("");

const workProjects = computed(() => projects.value.filter((p) => p.type === "work"));

const allTags = computed(() => {
  const set = new Set();
  workProjects.value.forEach((p) => (p.tags ?? []).forEach((t) => set.add(t)));
  return [...set];
});

const filtered = computed(() => {
  const q = query.value.trim().toLowerCase();
  return workProjects.value.filter((p) => {
    const matchTag = !activeTag.value || (p.tags ?? []).includes(activeTag.value);
    const matchQ =
      !q ||
      p.title.toLowerCase().includes(q) ||
      p.summary.toLowerCase().includes(q);
    return matchTag && matchQ;
  });
});

function formatViews(n) {
  return n >= 1000 ? `${(n / 1000).toFixed(1)}k` : String(n);
}

onMounted(async () => {
  try {
    const res = await fetchProjects({ type: "work" });
    projects.value = res.data ?? [];
  } catch (e) {
    loadError.value = e?.message ?? "加载失败";
  }
});
</script>

<template>
  <div class="page-inner">
    <div class="container">
      <h1 class="page-title">作品</h1>
      <p v-if="loadError" style="color: #fca5a5">{{ loadError }}</p>
      <div class="toolbar">
        <input
          v-model="query"
          type="search"
          class="search-input"
          placeholder="搜索作品…"
          aria-label="搜索作品"
        />
        <div class="tag-filters">
          <button
            type="button"
            class="tag"
            :class="{ 'is-active': !activeTag }"
            @click="activeTag = ''"
          >
            全部
          </button>
          <button
            v-for="t in allTags"
            :key="t"
            type="button"
            class="tag"
            :class="{ 'is-active': activeTag === t }"
            @click="activeTag = t"
          >
            {{ t }}
          </button>
        </div>
      </div>
      <div class="card-grid">
        <RouterLink
          v-for="p in filtered"
          :key="p.slug"
          :to="`/work/${p.slug}`"
          class="project-card"
          :class="{ 'is-featured': p.featured }"
        >
          <div class="project-card__cover" />
          <div class="project-card__body">
            <h2>{{ p.title }}</h2>
            <p>{{ p.summary }}</p>
            <div class="project-card__meta">
              <span>{{ p.year }}</span>
              <span>{{ formatViews(p.viewCount) }} 浏览</span>
            </div>
            <div class="list-tags">
              <span v-for="t in p.tags" :key="t" class="tag">{{ t }}</span>
            </div>
          </div>
        </RouterLink>
      </div>
      <p v-if="!filtered.length && !loadError" class="empty">暂无匹配项目</p>
    </div>
  </div>
</template>
