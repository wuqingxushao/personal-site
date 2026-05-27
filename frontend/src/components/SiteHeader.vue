<script setup>
import { computed, onMounted } from "vue";
import { storeToRefs } from "pinia";
import { useSiteContentStore } from "@/stores/siteContent";
import HeaderMenu from "@/components/HeaderMenu.vue";

const siteStore = useSiteContentStore();
const { navModules } = storeToRefs(siteStore);

const nav = computed(() =>
  navModules.value.map((m) => ({
    to: m.path,
    label: m.label,
    name: m.routeName,
  }))
);

onMounted(() => {
  siteStore.loadSite().catch(() => {});
});

function isNavActive(route, item) {
  if (route.name === item.name) return true;
  if (item.name === "work" && route.name === "work-detail") return true;
  if (item.name === "writing" && route.name === "writing-detail") return true;
  return false;
}
</script>

<template>
  <header class="site-header">
    <div class="container header-inner">
      <RouterLink class="brand-mark" to="/" aria-label="首页">
        <span class="brand-bar" />
        <span class="brand-bar" />
        <span class="brand-slash">/</span>
      </RouterLink>
      <nav class="nav-center" aria-label="主导航">
        <ul class="nav-links">
          <li v-for="item in nav" :key="item.to">
            <RouterLink :to="item.to" :class="{ 'is-active': isNavActive($route, item) }">
              {{ item.label }}
            </RouterLink>
          </li>
        </ul>
      </nav>
      <div class="header-actions">
        <HeaderMenu variant="site" />
      </div>
    </div>
  </header>
</template>
