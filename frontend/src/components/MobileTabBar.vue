<script setup>
const tabs = [
  { to: "/", label: "首页", name: "home" },
  { to: "/work", label: "作品", name: "work" },
  { to: "/writing", label: "日志", name: "writing" },
  { to: "/lab", label: "实验室", name: "lab" },
  { to: "/contact", label: "联系", name: "contact" },
];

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
