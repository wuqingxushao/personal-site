<script setup>
import { onMounted } from "vue";
import { useWeatherStore } from "@/stores/weather";
import WeatherBackground from "@/components/WeatherBackground.vue";
import SiteHeader from "@/components/SiteHeader.vue";
import MobileTabBar from "@/components/MobileTabBar.vue";
import SiteFooter from "@/components/SiteFooter.vue";

const weather = useWeatherStore();

onMounted(() => {
  weather.init();
});
</script>

<template>
  <WeatherBackground />
  <div class="page">
    <SiteHeader />
    <main class="main">
      <RouterView v-slot="{ Component }">
        <Transition name="fade" mode="out-in">
          <component :is="Component" />
        </Transition>
      </RouterView>
    </main>
    <SiteFooter />
    <MobileTabBar />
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
