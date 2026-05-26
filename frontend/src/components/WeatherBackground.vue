<script setup>

import { ref, computed } from "vue";

import { storeToRefs } from "pinia";

import { useWeatherStore, WEATHERS } from "@/stores/weather";

import { useWeatherCanvas } from "@/composables/useWeatherCanvas";



const weather = useWeatherStore();

const { active, rainBackground } = storeToRefs(weather);

const rainLayerStyle = computed(() => {
  if (active.value !== "rain") return undefined;
  const bg = rainBackground.value;
  const webp = bg.webp ? `url("${bg.webp}")` : null;
  const png = bg.png ? `url("${bg.png}")` : null;
  if (webp && png) {
    return { backgroundImage: `${png}, ${webp}` };
  }
  if (webp) return { backgroundImage: webp };
  if (png) return { backgroundImage: png };
  return undefined;
});

const canvasRef = ref(null);

const flashRef = ref(null);

const mouseLightRef = ref(null);



useWeatherCanvas(canvasRef, {

  flashEl: flashRef,

  mouseLightEl: mouseLightRef,

});

</script>



<template>

  <div

    class="weather-stage"

    :class="{ 'is-rain-storm': active === 'rain' }"

    aria-hidden="true"

  >

    <div

      v-for="w in WEATHERS"

      :key="w"

      class="weather-layer"

      :class="{ 'is-active': active === w }"

      :data-weather="w"

      :style="w === 'rain' ? rainLayerStyle : undefined"

    />



    <!-- Cyberpunk rain overlays (desktop index.html) -->

    <div v-show="active === 'rain'" class="storm-atmosphere">

      <div class="storm-clouds">

        <div class="storm-cloud storm-cloud-1" />

        <div class="storm-cloud storm-cloud-2" />

        <div class="storm-cloud storm-cloud-3" />

        <div class="storm-cloud storm-cloud-4" />

        <div class="storm-cloud storm-cloud-5" />

      </div>

      <div class="storm-fog">

        <div class="storm-fog-layer storm-fog-1" />

        <div class="storm-fog-layer storm-fog-2" />

        <div class="storm-fog-layer storm-fog-3" />

      </div>

      <div class="storm-ground-reflection" />

      <div ref="mouseLightRef" class="storm-mouse-light" />

    </div>



    <div class="weather-scrim" />



    <canvas ref="canvasRef" id="weather-canvas" />



    <div

      v-show="active === 'rain'"

      ref="flashRef"

      class="storm-flash-overlay"

    />

    <div v-show="active === 'rain'" class="storm-vignette" />

    <div v-show="active === 'rain'" class="storm-scanlines" />

  </div>

</template>


