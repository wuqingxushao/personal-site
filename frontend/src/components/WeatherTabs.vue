<script setup>
import { ref } from "vue";
import { storeToRefs } from "pinia";
import { WEATHERS, useWeatherStore } from "@/stores/weather";

const weather = useWeatherStore();
const {
  active,
  rainBackgroundId,
  rainBackground,
  rainBackgroundOptions,
  hasCustomRain,
  rainUploading,
  rainUploadError,
} = storeToRefs(weather);

const labels = { rain: "雨", snow: "雪", clear: "晴", fog: "雾" };
const fileInputRef = ref(null);

function pick(type) {
  weather.setWeather(type, { manual: true, source: "preview" });
}

function pickRainBg(id) {
  weather.setRainBackground(id);
  if (active.value !== "rain") {
    weather.setWeather("rain", { manual: true, source: "preview" });
  }
}

function openUpload() {
  rainUploadError.value = "";
  fileInputRef.value?.click();
}

async function onFileChange(event) {
  const input = event.target;
  const file = input.files?.[0];
  input.value = "";
  if (!file) return;
  try {
    await weather.uploadRainBackground(file);
  } catch {
    /* error shown via rainUploadError */
  }
}

async function removeUpload() {
  await weather.removeCustomRainBackground();
}
</script>

<template>
  <div class="weather-controls">
    <p class="weather-hint">
      背景随当地天气切换（雨 / 雪 / 晴 / 雾）。也可手动预览：
      <span class="weather-tabs" role="group" aria-label="手动切换天气背景">
        <button
          v-for="w in WEATHERS"
          :key="w"
          type="button"
          class="weather-tab"
          :class="{ 'is-active': active === w }"
          :aria-pressed="active === w"
          @click="pick(w)"
        >
          {{ labels[w] }}
        </button>
      </span>
    </p>

    <div v-show="active === 'rain'" class="rain-bg-panel">
      <p class="weather-hint weather-hint--rain-bg">
        雨天背景图（测试）：
        <span
          class="weather-tabs rain-bg-tabs"
          role="group"
          aria-label="切换雨天背景图"
        >
          <button
            v-for="bg in rainBackgroundOptions"
            :key="bg.id"
            type="button"
            class="weather-tab rain-bg-tab"
            :class="{ 'is-active': rainBackgroundId === bg.id }"
            :aria-pressed="rainBackgroundId === bg.id"
            :title="bg.hint"
            @click="pickRainBg(bg.id)"
          >
            {{ bg.label }}
          </button>
        </span>
      </p>

      <div class="rain-bg-actions">
        <input
          ref="fileInputRef"
          type="file"
          class="rain-bg-file-input"
          accept="image/*"
          @change="onFileChange"
        />
        <button
          type="button"
          class="weather-tab rain-bg-upload"
          :disabled="rainUploading"
          @click="openUpload"
        >
          {{ rainUploading ? "上传中…" : "上传图片" }}
        </button>
        <button
          v-if="hasCustomRain"
          type="button"
          class="weather-tab rain-bg-clear"
          :disabled="rainUploading"
          @click="removeUpload"
        >
          移除上传
        </button>
      </div>

      <span class="rain-bg-meta">{{ rainBackground.hint }}</span>
      <span v-if="rainUploadError" class="rain-bg-error" role="alert">
        {{ rainUploadError }}
      </span>
    </div>
  </div>
</template>
