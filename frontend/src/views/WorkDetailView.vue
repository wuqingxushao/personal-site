<script setup>
import { computed, onMounted } from "vue";
import { useRoute } from "vue-router";
import { projects } from "@/data/mock";

const route = useRoute();

const project = computed(() =>
  projects.find((p) => p.slug === route.params.slug && p.type === "work")
);

const siblings = computed(() => {
  const list = projects.filter((p) => p.type === "work");
  const idx = list.findIndex((p) => p.slug === route.params.slug);
  return {
    prev: idx > 0 ? list[idx - 1] : null,
    next: idx >= 0 && idx < list.length - 1 ? list[idx + 1] : null,
  };
});

onMounted(() => {
  if (project.value) {
    project.value.viewCount += 1;
  }
});
</script>

<template>
  <div v-if="project" class="page-inner">
    <div class="container container--narrow">
      <RouterLink class="back-link" to="/work">← 全部作品</RouterLink>
      <h1 class="page-title">{{ project.title }}</h1>
      <p class="detail-meta">
        {{ project.year }} · {{ project.role }} · {{ project.viewCount }} 次浏览
      </p>
      <div class="detail-cover" />
      <article class="case-study">
        <h2>Problem</h2>
        <p>{{ project.summary }} — 需要一套可扩展、可维护的解决方案。</p>
        <h2>Process</h2>
        <p>从需求拆解、原型验证到迭代交付，保持设计与实现同步。</p>
        <h2>Outcome</h2>
        <p>形成可复用的模块与文档，支持后续持续演进。</p>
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
  <div v-else class="page-inner container">
    <p>项目不存在</p>
    <RouterLink to="/work">返回作品列表</RouterLink>
  </div>
</template>
