<script setup>
import { ref, computed } from "vue";
import { storeToRefs } from "pinia";
import { useWeatherStore, WEATHERS } from "@/stores/weather";
import { backgroundToLayerStyle } from "@/data/weatherBackgrounds";
import { useWeatherCanvas } from "@/composables/useWeatherCanvas";

const weather = useWeatherStore();
const { active } = storeToRefs(weather);

const layerStyleByWeather = computed(() => {
  const styles = {};
  for (const w of WEATHERS) {
    styles[w] = backgroundToLayerStyle(weather.backgroundFor(w));
  }
  return styles;
});

const canvasRef = ref(null);
const flashRef = ref(null);

useWeatherCanvas(canvasRef, {
  flashEl: flashRef,
});
</script>

<template>
  <div
    class="weather-stage"
    :class="{
      'is-rain-storm': active === 'rain',
      'is-snow-storm': active === 'snow',
    }"
    aria-hidden="true"
  >
    <div
      v-for="w in WEATHERS"
      :key="w"
      class="weather-layer"
      :class="{ 'is-active': active === w }"
      :data-weather="w"
      :style="layerStyleByWeather[w]"
    />

    <div v-show="active === 'rain'" class="storm-atmosphere">
      <div class="storm-clouds">
        <div class="storm-cloud storm-cloud-1" />
        <div class="storm-cloud storm-cloud-2" />
        <div class="storm-cloud storm-cloud-3" />
        <div class="storm-cloud storm-cloud-4" />
        <div class="storm-cloud storm-cloud-5" />
      </div>
      <div class="storm-ground-reflection" />
    </div>

    <div class="weather-scrim" />

    <canvas ref="canvasRef" id="weather-canvas" />

    <div
      v-show="active === 'rain'"
      ref="flashRef"
      class="storm-flash-overlay"
    />

    <div
      v-show="active === 'rain' || active === 'snow'"
      class="storm-vignette"
      :class="{
        'storm-vignette--snow': active === 'snow',
      }"
    />

    <div v-show="active === 'rain'" class="storm-scanlines" />
  </div>
</template>
