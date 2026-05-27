<script setup>
import { computed, ref, watch } from "vue";
import { storeToRefs } from "pinia";
import { CUSTOM_BACKGROUND_ID, UPLOADED_BACKGROUND_ID } from "@/data/weatherBackgrounds";
import { useAuthStore } from "@/stores/auth";
import { WEATHERS, LABELS, useWeatherStore } from "@/stores/weather";
import WeatherPopoverIcon from "@/components/weather/WeatherPopoverIcon.vue";

const weather = useWeatherStore();
const auth = useAuthStore();
const { role } = storeToRefs(auth);
const {
  mode,
  isCustomMode,
  locationDisplay,
  hasLocation,
  locationSearching,
  locationSearchError,
  liveStatusText,
  liveLoading,
  liveWeatherType,
  active,
  activeBackgroundId,
  activeBackground,
  activeBackgroundOptions,
  hasCustomActiveBackground,
  activeWeatherLabel,
  bgUploading,
  bgUploadError,
} = storeToRefs(weather);

const fileInputRef = ref(null);
const locationQuery = ref("");
const locationResults = ref([]);
const showLocationResults = ref(false);
const locationSearched = ref(false);
let locationSearchTimer = null;

const WEATHER_ICON = {
  rain: "rain",
  snow: "snow",
  clear: "sun",
  fog: "fog",
};

const PRESET_ICON = {
  "uhd-full": "frame",
  clean: "soft",
  uploaded: "upload",
};

const presetBackgrounds = computed(() =>
  activeBackgroundOptions.value.filter((bg) => {
    if (bg.id === CUSTOM_BACKGROUND_ID) return false;
    if (bg.id === UPLOADED_BACKGROUND_ID) return role.value === "ADMIN";
    return true;
  })
);

const isCustomBackgroundActive = computed(() =>
  activeBackgroundId.value === CUSTOM_BACKGROUND_ID
    || activeBackgroundId.value === UPLOADED_BACKGROUND_ID
);

const locationParts = computed(() => {
  if (!hasLocation.value) return [];
  const label = String(locationDisplay.value || "").trim();
  if (!label || label === "未设置") return [];
  return label.split(/\s*·\s*/).filter(Boolean);
});

const backgroundStatusText = computed(
  () => `${activeWeatherLabel.value} · ${mode.value === "live" ? "实时" : "自定义"}`
);

function setMode(next) {
  weather.setMode(next);
}

function pick(type) {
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
    /* shown in bgUploadError */
  }
}

async function removeUpload() {
  await weather.removeCustomBackground(active.value);
}

function refreshLive() {
  weather.refreshLiveWeather();
}

async function runLocationSearch(q) {
  locationSearched.value = true;
  const results = await weather.searchLocation(q);
  locationResults.value = results;
  showLocationResults.value = true;
  return results;
}

async function onLocationSearch() {
  const q = locationQuery.value.trim();
  if (q.length < 2) {
    locationResults.value = [];
    showLocationResults.value = false;
    locationSearched.value = false;
    return;
  }
  const results = await runLocationSearch(q);
  if (results.length === 1) {
    await pickPlace(results[0]);
  }
}

watch(locationQuery, (value) => {
  clearTimeout(locationSearchTimer);
  const q = String(value || "").trim();
  if (q.length < 2) {
    locationResults.value = [];
    showLocationResults.value = false;
    locationSearched.value = false;
    return;
  }
  locationSearchTimer = window.setTimeout(() => {
    runLocationSearch(q);
  }, 400);
});

async function pickPlace(place) {
  locationQuery.value = place.label;
  showLocationResults.value = false;
  locationResults.value = [];
  await weather.setLocation(place.lat, place.lon, place.label);
}

function useDeviceLocation() {
  weather.requestDeviceLocation();
}

function onLocationBlur() {
  window.setTimeout(() => {
    showLocationResults.value = false;
  }, 280);
}
</script>

<template>
  <div class="weather-popover" role="dialog" aria-label="天气设置">
    <div class="weather-popover__mode" role="group" aria-label="天气模式">
      <button
        type="button"
        class="weather-popover__mode-btn"
        :class="{ 'is-active': mode === 'live' }"
        @click="setMode('live')"
      >
        实时
      </button>
      <button
        type="button"
        class="weather-popover__mode-btn"
        :class="{ 'is-active': mode === 'custom' }"
        @click="setMode('custom')"
      >
        自定义
      </button>
    </div>

    <section class="weather-popover__block" aria-labelledby="weather-location-label">
      <p id="weather-location-label" class="weather-popover__label">位置</p>
      <p class="weather-popover__current" :class="{ 'is-empty': !hasLocation }">
        {{ locationDisplay }}
      </p>

      <div class="weather-popover__field">
        <label class="weather-popover__search">
          <WeatherPopoverIcon name="search" :size="14" class="weather-popover__search-icon" />
          <input
            v-model="locationQuery"
            type="search"
            class="weather-popover__input"
            placeholder="搜索城市"
            autocomplete="off"
            :disabled="locationSearching"
            @keydown.enter.prevent="onLocationSearch"
            @blur="onLocationBlur"
            @focus="locationSearched = false"
          />
        </label>
        <button
          type="button"
          class="weather-popover__field-btn"
          :disabled="locationSearching"
          @click="onLocationSearch"
        >
          搜索
        </button>
      </div>

      <ul
        v-if="showLocationResults && locationResults.length"
        class="weather-popover__results"
        role="listbox"
      >
        <li v-for="(place, i) in locationResults" :key="`${place.lat}-${place.lon}-${i}`">
          <button type="button" role="option" @mousedown.prevent="pickPlace(place)">
            {{ place.label }}
          </button>
        </li>
      </ul>

      <div class="weather-popover__loc-tags">
        <button
          type="button"
          class="weather-popover__tag"
          :class="{ 'is-busy': locationSearching }"
          :disabled="locationSearching"
          @click="useDeviceLocation"
        >
          <WeatherPopoverIcon name="locate" :size="13" />
          {{ locationSearching ? "定位中" : "当前位置" }}
        </button>
        <span
          v-for="(part, index) in locationParts"
          :key="`${part}-${index}`"
          class="weather-popover__tag weather-popover__tag--static"
        >
          <WeatherPopoverIcon v-if="index === 0" name="pin" :size="13" />
          {{ part }}
        </span>
        <button
          v-if="mode === 'live' && hasLocation"
          type="button"
          class="weather-popover__tag"
          :disabled="liveLoading"
          @click="refreshLive"
        >
          刷新天气
        </button>
      </div>

      <p
        v-if="locationQuery.trim().length >= 2 && locationSearched && !locationSearching && !locationResults.length"
        class="weather-popover__hint"
      >
        未找到匹配城市，请换关键词或尝试拼音
      </p>
      <p v-if="locationQuery.trim().length === 1" class="weather-popover__hint">至少输入 2 个字</p>
      <p v-if="locationSearchError" class="weather-popover__error">{{ locationSearchError }}</p>
    </section>

    <div class="weather-popover__status-split" aria-label="天气与背景状态">
      <div class="weather-popover__status-cell">
        <WeatherPopoverIcon :name="WEATHER_ICON[liveWeatherType] || 'sun'" :size="18" />
        <span>{{ liveLoading ? "获取中…" : liveStatusText }}</span>
      </div>
      <div class="weather-popover__status-divider" aria-hidden="true" />
      <div class="weather-popover__status-cell">
        <WeatherPopoverIcon :name="WEATHER_ICON[active] || 'rain'" :size="18" />
        <span>{{ backgroundStatusText }}</span>
      </div>
    </div>

    <template v-if="isCustomMode">
      <section class="weather-popover__block" aria-labelledby="weather-type-label">
        <p id="weather-type-label" class="weather-popover__label">天气类型</p>
        <div class="weather-popover__tile-grid weather-popover__tile-grid--4" role="group" aria-label="选择天气">
          <button
            v-for="w in WEATHERS"
            :key="w"
            type="button"
            class="weather-popover__tile"
            :class="{ 'is-active': active === w }"
            @click="pick(w)"
          >
            <WeatherPopoverIcon :name="WEATHER_ICON[w]" :size="18" />
            <span>{{ LABELS[w] }}</span>
          </button>
        </div>
      </section>

      <section class="weather-popover__block" aria-labelledby="weather-bg-label">
        <p id="weather-bg-label" class="weather-popover__label">背景预设</p>
        <div class="weather-popover__tile-grid" role="group" :aria-label="`${activeWeatherLabel}天背景预设`">
          <button
            v-for="bg in presetBackgrounds"
            :key="bg.id"
            type="button"
            class="weather-popover__tile weather-popover__tile--wide"
            :class="{ 'is-active': activeBackgroundId === bg.id }"
            :title="bg.hint"
            @click="pickBg(bg.id)"
          >
            <WeatherPopoverIcon :name="PRESET_ICON[bg.id] || 'frame'" :size="16" />
            <span>{{ bg.label }}</span>
          </button>
        </div>
      </section>

      <section class="weather-popover__block" aria-labelledby="weather-custom-label">
        <p id="weather-custom-label" class="weather-popover__label">自定义背景</p>
        <input
          ref="fileInputRef"
          type="file"
          class="weather-bg-file-input"
          accept="image/*"
          @change="onFileChange"
        />
        <div class="weather-popover__custom-footer">
          <div class="weather-popover__custom-actions">
            <button
              type="button"
              class="weather-popover__chip weather-popover__chip--grow"
              :disabled="bgUploading"
              @click="openUpload"
            >
              <WeatherPopoverIcon name="upload" :size="14" />
              {{ bgUploading ? "上传中…" : "上传图片" }}
            </button>
            <button
              type="button"
              class="weather-popover__chip weather-popover__chip--danger"
              :disabled="bgUploading || !hasCustomActiveBackground"
              @click="removeUpload"
            >
              <WeatherPopoverIcon name="trash" :size="14" />
              移除
            </button>
          </div>
          <p
            v-if="isCustomBackgroundActive && activeBackground?.hint"
            class="weather-popover__meta weather-popover__meta--inline"
          >
            {{ activeBackground.hint }}
          </p>
        </div>
        <p v-if="bgUploadError" class="weather-popover__error">{{ bgUploadError }}</p>
      </section>
    </template>

    <p v-else class="weather-popover__hint">
      背景随所选位置的天气自动切换；选「自定义」可固定天气与背景图。
    </p>
  </div>
</template>
