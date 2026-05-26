<script setup>
import { computed } from "vue";
import { projects } from "@/data/mock";

const labItems = computed(() => projects.filter((p) => p.type === "lab"));

function formatViews(n) {
  return n >= 1000 ? `${(n / 1000).toFixed(1)}k` : String(n);
}
</script>

<template>
  <div class="page-inner">
    <div class="container">
      <h1 class="page-title">实验室</h1>
      <p class="page-lead">实验性小工具、开源尝试与未完成但有趣的方向。</p>
      <div class="card-grid card-grid--lab">
        <article v-for="item in labItems" :key="item.slug" class="project-card">
          <div class="project-card__cover project-card__cover--lab" />
          <div class="project-card__body">
            <h2>{{ item.title }}</h2>
            <p>{{ item.summary }}</p>
            <div class="project-card__meta">
              <span>{{ item.year }}</span>
              <span>{{ formatViews(item.viewCount) }} 浏览</span>
            </div>
            <div class="list-tags">
              <span v-for="t in item.tags" :key="t" class="tag">{{ t }}</span>
            </div>
            <div v-if="item.links" class="card-links">
              <a v-if="item.links.demo" :href="item.links.demo" target="_blank" rel="noopener">
                Demo ↗
              </a>
              <a v-if="item.links.github" :href="item.links.github" target="_blank" rel="noopener">
                GitHub ↗
              </a>
            </div>
          </div>
        </article>
      </div>
    </div>
  </div>
</template>
