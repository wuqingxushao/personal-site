<script setup>
import { storeToRefs } from "pinia";
import { useWeatherStore } from "@/stores/weather";

const weather = useWeatherStore();
const { badgeText } = storeToRefs(weather);

const nav = [
  { to: "/", label: "首页", name: "home" },
  { to: "/writing", label: "日志", name: "writing" },
  { to: "/work", label: "作品", name: "work" },
  { to: "/lab", label: "实验室", name: "lab" },
  { to: "/contact", label: "联系", name: "contact" },
];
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
            <RouterLink
              :to="item.to"
              :class="{ 'is-active': $route.name === item.name || ($route.name === 'work-detail' && item.name === 'work') || ($route.name === 'writing-detail' && item.name === 'writing') }"
            >
              {{ item.label }}
            </RouterLink>
          </li>
        </ul>
      </nav>
      <div class="header-actions">
        <span class="weather-badge" :title="badgeText">{{ badgeText }}</span>
        <button type="button" class="icon-btn" aria-label="菜单" disabled>
          <span /><span />
        </button>
      </div>
    </div>
  </header>
</template>
