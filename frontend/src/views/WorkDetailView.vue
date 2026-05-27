<script setup>
import { ref, computed, onMounted, watch } from "vue";
import { useRoute } from "vue-router";
import { fetchProject, fetchProjects, recordProjectView } from "@/api/public";
import { mediaUrl } from "@/utils/mediaUrl";

const route = useRoute();

const project = ref(null);
const siblings = ref({ prev: null, next: null });
const loadError = ref("");

const bodySections = computed(() => {
  const body = project.value?.body;
  if (!body || typeof body !== "object") return [];
  return Object.entries(body).map(([title, content]) => ({
    title,
    content: String(content),
  }));
});

async function loadProject() {
  loadError.value = "";
  project.value = null;
  try {
    const slug = route.params.slug;
    const [detailRes, listRes] = await Promise.all([
      fetchProject(slug, "work"),
      fetchProjects({ type: "work" }),
    ]);
    project.value = detailRes.data;
    const list = listRes.data ?? [];
    const idx = list.findIndex((p) => p.slug === slug);
    siblings.value = {
      prev: idx > 0 ? list[idx - 1] : null,
      next: idx >= 0 && idx < list.length - 1 ? list[idx + 1] : null,
    };
    recordProjectView(slug, "work").catch(() => {});
  } catch (e) {
    loadError.value = e?.message ?? "加载失败";
  }
}

watch(() => route.params.slug, loadProject, { immediate: true });
</script>

<template>
  <div v-if="project" class="page-inner">
    <div class="container container--narrow">
      <RouterLink class="back-link" to="/work">← 全部作品</RouterLink>
      <h1 class="page-title">{{ project.title }}</h1>
      <p class="detail-meta">
        {{ project.year }} · {{ project.role }} · {{ project.viewCount }} 次浏览
      </p>
      <div
        v-if="project.cover"
        class="detail-cover"
        :style="{ backgroundImage: `url(${mediaUrl(project.cover)})` }"
      />
      <div v-else class="detail-cover" />
      <article class="case-study">
        <template v-if="bodySections.length">
          <template v-for="section in bodySections" :key="section.title">
            <h2>{{ section.title }}</h2>
            <p>{{ section.content }}</p>
          </template>
        </template>
        <template v-else>
          <h2>概述</h2>
          <p>{{ project.summary }}</p>
        </template>
      </article>
      <nav class="sibling-nav">
        <RouterLink v-if="siblings.prev" :to="`/work/${siblings.prev.slug}`">
          ← {{ siblings.prev.title }}
        </RouterLink>
        <span v-else />
        <RouterLink v-if="siblings.next" :to="`/work/${siblings.next.slug}`">
          {{ siblings.next.title }} →
        </RouterLink>
      </nav>
    </div>
  </div>
  <div v-else-if="loadError" class="page-inner container">
    <p>{{ loadError }}</p>
    <RouterLink to="/work">返回作品列表</RouterLink>
  </div>
  <div v-else class="page-inner container">
    <p>加载中…</p>
  </div>
</template>
