<script setup>
import { computed, onMounted, watch } from "vue";
import { useRoute } from "vue-router";
import { useWeatherStore } from "@/stores/weather";
import { useSiteContentStore } from "@/stores/siteContent";
import { applySiteTheme } from "@/utils/siteTheme";
import WeatherBackground from "@/components/WeatherBackground.vue";
import SiteHeader from "@/components/SiteHeader.vue";
import MobileTabBar from "@/components/MobileTabBar.vue";
import SiteFooter from "@/components/SiteFooter.vue";

const weather = useWeatherStore();
const siteStore = useSiteContentStore();
const route = useRoute();
const hideChrome = computed(() => Boolean(route.meta.hideChrome));
const isAuthForm = computed(() => route.name === "login" || route.name === "register");
const isAdminRoute = computed(() => route.path.startsWith("/admin"));

function applyPublicTheme() {
  if (route.path.startsWith("/admin")) return;
  applySiteTheme("public", siteStore.site?.theme);
}

onMounted(() => {
  weather.init();
  siteStore.loadSite().then(applyPublicTheme).catch(() => {});
});

watch(
  () => [route.path, siteStore.site?.theme],
  () => applyPublicTheme(),
  { deep: true }
);
</script>

<template>
  <WeatherBackground />
  <div class="page">
    <SiteHeader v-if="!hideChrome" />
    <main
      class="main"
      :class="{
        'main--auth': isAuthForm,
        'main--admin': isAdminRoute,
        'main--home': route.name === 'home',
      }"
    >
      <RouterView v-slot="{ Component, route: activeRoute }">
        <component v-if="isAdminRoute" :is="Component" />
        <Transition v-else name="fade" mode="out-in">
          <component :is="Component" :key="activeRoute.path" />
        </Transition>
      </RouterView>
    </main>
    <SiteFooter v-if="!hideChrome && route.name !== 'home'" />
    <MobileTabBar v-if="!hideChrome && route.name !== 'home'" />
  </div>
</template>

<style scoped>
.page {
  position: relative;
  z-index: 1;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.main {
  flex: 1;
  padding-top: 4.25rem;
  padding-bottom: 4.5rem;
}

@media (min-width: 901px) {
  .main {
    padding-bottom: 0;
  }
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.28s cubic-bezier(0.22, 1, 0.36, 1);
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
