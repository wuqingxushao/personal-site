<script setup>
import { computed, onMounted } from "vue";
import { storeToRefs } from "pinia";
import { useSiteContentStore } from "@/stores/siteContent";

const siteStore = useSiteContentStore();
const { navModules } = storeToRefs(siteStore);

const tabs = computed(() =>
  navModules.value.map((m) => ({
    to: m.path,
    label: m.label,
    name: m.routeName,
  }))
);

onMounted(() => {
  siteStore.loadSite().catch(() => {});
});

function isActive(route, item) {
  if (route.name === item.name) return true;
  if (item.name === "work" && route.name === "work-detail") return true;
  if (item.name === "writing" && route.name === "writing-detail") return true;
  return false;
}
</script>

<template>
  <nav class="mobile-tab-bar" aria-label="底部导航">
    <RouterLink
      v-for="tab in tabs"
      :key="tab.to"
      :to="tab.to"
      class="tab-item"
      :class="{ 'is-active': isActive($route, tab) }"
    >
      {{ tab.label }}
    </RouterLink>
  </nav>
</template>
