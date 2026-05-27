<script setup>
import { computed, onMounted } from "vue";
import { useSiteContentStore } from "@/stores/siteContent";

defineProps({
  hint: {
    type: String,
    default: "",
  },
});

const siteStore = useSiteContentStore();

const brandLabel = computed(() => {
  const name = siteStore.site?.name ?? "SITE";
  return name.replace(/\s+/g, "").slice(0, 12).toUpperCase() || "SITE";
});

onMounted(() => {
  siteStore.loadSite();
});
</script>

<template>
  <div class="auth-aside">
    <div class="brand-row">
      <div class="brand">{{ brandLabel }}</div>
      <RouterLink class="home-link" to="/">← 返回站点</RouterLink>
    </div>

    <div class="auth-aside-body">
      <p class="auth-tagline">{{ siteStore.site?.tagline ?? "…" }}</p>
      <p v-if="hint" class="auth-hint">{{ hint }}</p>
    </div>
  </div>
</template>
