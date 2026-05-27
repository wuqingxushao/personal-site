<script setup>
import { ref, computed } from "vue";
import { storeToRefs } from "pinia";
import { WEATHERS, useWeatherStore } from "@/stores/weather";

const weather = useWeatherStore();
const {
  active,
  activeBackgroundId,
  activeBackground,
  activeBackgroundOptions,
  hasCustomActiveBackground,
  bgUploading,
  bgUploadError,
} = storeToRefs(weather);

const labels = { rain: "雨", snow: "雪", clear: "晴", fog: "雾" };
const fileInputRef = ref(null);

const activeLabel = computed(() => labels[active.value] || active.value);

function pick(type) {
  if (weather.mode !== "custom") {
    weather.setMode("custom");
  }
  weather.setWeather(type, { source: "preview" });
}

function pickBg(id) {
  weather.setBackgroundForWeather(active.value, id);
}

function openUpload() {
  bgUploadError.value = "";
  fileInputRef.value?.click();
}

async function onFileChange(event) {
  const input = event.target;
  const file = input.files?.[0];
  input.value = "";
  if (!file) return;
  try {
    await weather.uploadBackground(file, active.value);
  } catch {
    /* error shown via bgUploadError */
  }
}

async function removeUpload() {
  await weather.removeCustomBackground(active.value);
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

    <div class="weather-bg-panel">
      <p class="weather-hint weather-hint--bg-picker">
        {{ activeLabel }}天背景图（测试）：
        <span
          class="weather-tabs weather-bg-tabs"
          role="group"
          :aria-label="`${activeLabel}天背景图切换`"
        >
          <button
            v-for="bg in activeBackgroundOptions"
            :key="bg.id"
            type="button"
            class="weather-tab weather-bg-tab"
            :class="{ 'is-active': activeBackgroundId === bg.id }"
            :aria-pressed="activeBackgroundId === bg.id"
            :title="bg.hint"
            @click="pickBg(bg.id)"
          >
            {{ bg.label }}
          </button>
        </span>
      </p>

      <div class="weather-bg-actions">
        <input
          ref="fileInputRef"
          type="file"
          class="weather-bg-file-input"
          accept="image/*"
          @change="onFileChange"
        />
        <button
          type="button"
          class="weather-tab weather-bg-upload"
          :disabled="bgUploading"
          @click="openUpload"
        >
          {{ bgUploading ? "上传中…" : "上传图片" }}
        </button>
        <button
          v-if="hasCustomActiveBackground"
          type="button"
          class="weather-tab weather-bg-clear"
          :disabled="bgUploading"
          @click="removeUpload"
        >
          移除上传
        </button>
      </div>

      <span class="weather-bg-meta">{{ activeBackground.hint }}</span>
      <span v-if="bgUploadError" class="weather-bg-error" role="alert">
        {{ bgUploadError }}
      </span>
    </div>
  </div>
</template>
