<script setup>
import { ref, onMounted, onUnmounted, watch } from "vue";
import { useRouter } from "vue-router";
import { storeToRefs } from "pinia";
import { useAuthStore } from "@/stores/auth";
import { useWeatherStore } from "@/stores/weather";
import WeatherPopover from "@/components/WeatherPopover.vue";

defineProps({
  variant: {
    type: String,
    default: "site",
    validator: (value) => ["site", "admin"].includes(value),
  },
});

const router = useRouter();
const auth = useAuthStore();
const weather = useWeatherStore();
const { isAuthenticated } = storeToRefs(auth);

const menuOpen = ref(false);
const weatherOpen = ref(false);
const rootRef = ref(null);

function toggleMenu() {
  weatherOpen.value = false;
  menuOpen.value = !menuOpen.value;
}

function closeMenu() {
  menuOpen.value = false;
}

function closeWeather() {
  weatherOpen.value = false;
}

function closeAll() {
  closeMenu();
  closeWeather();
}

function openWeather() {
  closeMenu();
  weatherOpen.value = true;
  weather.refreshLiveWeather();
}

function goLogin() {
  closeAll();
  router.push("/login?redirect=/admin");
}

function goAdmin() {
  closeAll();
  router.push("/admin");
}

function goPublicSite() {
  closeAll();
  window.open("/", "_blank", "noopener,noreferrer");
}

function goWeatherSettings() {
  closeAll();
  router.push("/admin/weather");
}

function adminLogout() {
  closeAll();
  auth.logout();
  router.push("/login");
}

function onDocumentPointerDown(event) {
  if (!rootRef.value?.contains(event.target)) {
    closeAll();
  }
}

function onKeydown(event) {
  if (event.key !== "Escape") return;
  if (weatherOpen.value) {
    event.preventDefault();
    closeWeather();
    return;
  }
  if (menuOpen.value) {
    event.preventDefault();
    closeMenu();
  }
}

watch(weatherOpen, (isOpen) => {
  if (isOpen) weather.refreshLiveWeather();
});

onMounted(() => {
  document.addEventListener("pointerdown", onDocumentPointerDown);
  document.addEventListener("keydown", onKeydown);
});

onUnmounted(() => {
  document.removeEventListener("pointerdown", onDocumentPointerDown);
  document.removeEventListener("keydown", onKeydown);
});
</script>

<template>
  <nav ref="rootRef" class="header-menu" aria-label="快捷操作">
    <button
      type="button"
      class="icon-btn header-menu__trigger"
      :class="{ 'is-open': menuOpen || weatherOpen }"
      aria-label="打开菜单"
      aria-haspopup="menu"
      :aria-expanded="menuOpen || weatherOpen"
      @click="toggleMenu"
    >
      <span aria-hidden="true" />
      <span aria-hidden="true" />
    </button>

    <Transition name="header-menu">
      <div v-if="menuOpen" class="header-menu__drop" role="menu">
        <template v-if="variant === 'admin'">
          <button type="button" class="header-link" role="menuitem" @click="goPublicSite">
            站点 ↗
          </button>
          <button type="button" class="header-link" role="menuitem" @click="goWeatherSettings">
            天气背景
          </button>
          <button type="button" class="header-link" role="menuitem" @click="adminLogout">
            退出
          </button>
        </template>
        <template v-else>
          <button
            v-if="!isAuthenticated"
            type="button"
            class="header-link"
            role="menuitem"
            @click="goLogin"
          >
            登录
          </button>
          <button v-else type="button" class="header-link" role="menuitem" @click="goAdmin">
            管理
          </button>
        </template>
        <button type="button" class="header-link" role="menuitem" @click="openWeather">
          天气
        </button>
      </div>
    </Transition>

    <Transition name="weather-popover">
      <WeatherPopover v-if="weatherOpen" />
    </Transition>
  </nav>
</template>
