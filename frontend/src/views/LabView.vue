<script setup>
import { ref, onMounted } from "vue";
import { fetchLab } from "@/api/public";

const labItems = ref([]);
const loadError = ref("");

function formatViews(n) {
  return n >= 1000 ? `${(n / 1000).toFixed(1)}k` : String(n);
}

onMounted(async () => {
  try {
    const res = await fetchLab();
    labItems.value = res.data ?? [];
  } catch (e) {
    loadError.value = e?.message ?? "加载失败";
  }
});
</script>

<template>
  <div class="page-inner">
    <div class="container">
      <h1 class="page-title">实验室</h1>
      <p class="page-lead">实验性小工具、开源尝试与未完成但有趣的方向。</p>
      <p v-if="loadError" style="color: #fca5a5">{{ loadError }}</p>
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
              <a
                v-if="item.links.github"
                :href="item.links.github"
                target="_blank"
                rel="noopener"
              >
                GitHub ↗
              </a>
            </div>
          </div>
        </article>
      </div>
    </div>
  </div>
</template>
