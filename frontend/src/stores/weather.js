import { defineStore } from "pinia";
import { ref, computed } from "vue";
import {
  WEATHERS,
  WEATHER_BACKGROUND_PRESETS,
  CUSTOM_BACKGROUND_ID,
  UPLOADED_BACKGROUND_ID,
  isUploadedBackgroundId,
  getBackgroundById,
  loadBackgroundIds,
  saveBackgroundId,
} from "@/data/weatherBackgrounds";
import { mediaUrl } from "@/utils/mediaUrl";
import {
  loadWeatherPreferences,
  saveWeatherPreferences,
} from "@/utils/weatherPreferences";
import {
  fetchWeatherAt,
  fetchWeatherCurrent,
  searchWeatherPlaces,
  fetchWeatherPreferences,
} from "@/api/public";
import {
  adminUploadMedia,
  adminSetWeatherCustomBackground,
  adminClearWeatherCustomBackground,
} from "@/api/admin";
import { useAuthStore } from "@/stores/auth";
import { resolveAuthToken } from "@/utils/authToken";

export { WEATHERS };

export const LABELS = { rain: "雨", snow: "雪", clear: "晴", fog: "雾" };

let liveIntervalId = null;
let initialized = false;

function isSecureGeolocationContext() {
  if (typeof window === "undefined") return true;
  const { protocol, hostname } = window.location;
  if (protocol === "https:") return true;
  return hostname === "localhost" || hostname === "127.0.0.1";
}

function isCoordOnlyLabel(label) {
  return /^-?\d+\.\d{1,2},\s*-?\d+\.\d{1,2}$/.test(String(label || "").trim());
}

function formatDimensionsHint(width, height) {
  if (!width || !height) return null;
  return `${width}×${height}`;
}

function readImageDimensionsHint(file) {
  if (!file || typeof window === "undefined") {
    return Promise.resolve(null);
  }
  return new Promise((resolve) => {
    const url = URL.createObjectURL(file);
    const img = new Image();
    img.onload = () => {
      const hint = formatDimensionsHint(img.naturalWidth, img.naturalHeight);
      URL.revokeObjectURL(url);
      resolve(hint);
    };
    img.onerror = () => {
      URL.revokeObjectURL(url);
      resolve(null);
    };
    img.src = url;
  });
}

function readUrlDimensionsHint(url) {
  if (!url || typeof window === "undefined") {
    return Promise.resolve(null);
  }
  return new Promise((resolve) => {
    const img = new Image();
    img.onload = () =>
      resolve(formatDimensionsHint(img.naturalWidth, img.naturalHeight));
    img.onerror = () => resolve(null);
    img.src = url;
  });
}

export const useWeatherStore = defineStore("weather", () => {
  const active = ref("fog");
  const mode = ref("live");
  const source = ref("live");
  const backgroundIdByWeather = ref({
    rain: WEATHER_BACKGROUND_PRESETS.rain[0].id,
    snow: WEATHER_BACKGROUND_PRESETS.snow[0].id,
    clear: WEATHER_BACKGROUND_PRESETS.clear[0].id,
    fog: WEATHER_BACKGROUND_PRESETS.fog[0].id,
  });
  const customByWeather = ref({
    rain: null,
    snow: null,
    clear: null,
    fog: null,
  });
  const presetOverridesByWeather = ref({
    rain: {},
    snow: {},
    clear: {},
    fog: {},
  });
  const bgUploading = ref(false);
  const bgUploadError = ref("");

  const locationLabel = ref("");
  const coordinates = ref({ lat: null, lon: null });
  const locationSearching = ref(false);
  const locationSearchError = ref("");
  const liveWeatherType = ref("fog");
  const liveTemperature = ref(null);
  const liveLoading = ref(false);
  const liveError = ref("");

  const hasLocation = computed(() => {
    const { lat, lon } = coordinates.value;
    return Number.isFinite(lat) && Number.isFinite(lon);
  });

  const locationDisplay = computed(() => {
    if (locationLabel.value) return locationLabel.value;
    if (hasLocation.value) {
      const { lat, lon } = coordinates.value;
      return `${lat.toFixed(2)}, ${lon.toFixed(2)}`;
    }
    return "未设置";
  });

  const isCustomMode = computed(() => mode.value === "custom");
  const manualOverride = computed(() => mode.value === "custom");

  function applySiteBackgroundAssets(data) {
    if (data?.backgroundIds) {
      const next = { ...backgroundIdByWeather.value };
      for (const weather of WEATHERS) {
        const id = data.backgroundIds[weather];
        if (id) next[weather] = id;
      }
      backgroundIdByWeather.value = next;
    }
    const custom = { rain: null, snow: null, clear: null, fog: null };
    if (data?.customBackgrounds) {
      for (const weather of WEATHERS) {
        const entry = data.customBackgrounds[weather];
        if (entry?.url) {
          const baseUrl = mediaUrl(entry.url);
          const url =
            entry.mediaId && baseUrl
              ? `${baseUrl}${baseUrl.includes("?") ? "&" : "?"}v=${entry.mediaId}`
              : baseUrl;
          custom[weather] = {
            url,
            hint: entry.mediaId ? `媒体 #${entry.mediaId}` : "上传",
          };
          readUrlDimensionsHint(url).then((dimHint) => {
            if (!dimHint || !customByWeather.value[weather]) return;
            customByWeather.value = {
              ...customByWeather.value,
              [weather]: {
                ...customByWeather.value[weather],
                hint: dimHint,
              },
            };
          });
        }
      }
    }
    customByWeather.value = custom;

    const presets = { rain: {}, snow: {}, clear: {}, fog: {} };
    if (data?.presetBackgrounds) {
      for (const weather of WEATHERS) {
        const row = data.presetBackgrounds[weather];
        if (!row) continue;
        for (const [presetId, entry] of Object.entries(row)) {
          if (entry?.url) {
            const baseUrl = mediaUrl(entry.url);
            const bust =
              entry.mediaId && baseUrl
                ? `${baseUrl}${baseUrl.includes("?") ? "&" : "?"}v=${entry.mediaId}`
                : baseUrl;
            presets[weather][presetId] = {
              url: bust,
              mediaId: entry.mediaId,
            };
          }
        }
      }
    }
    presetOverridesByWeather.value = presets;
  }

  function presetOverridesFor(weather) {
    return presetOverridesByWeather.value[weather] ?? {};
  }

  function loadLocalVisitorPrefs(serverPrefs) {
    const local = loadWeatherPreferences();
    mode.value = local.mode === "custom" ? "custom" : "live";
    if (WEATHERS.includes(local.customWeather)) {
      active.value = local.customWeather;
    }
    if (!serverPrefs?.backgroundIds) {
      backgroundIdByWeather.value = loadBackgroundIds();
    }
    source.value = mode.value === "custom" ? "preview" : "live";
  }

  function persistVisitorPrefs() {
    saveWeatherPreferences({
      mode: mode.value,
      customWeather: active.value,
    });
  }

  function applyPayload(d) {
    if (!d) return null;
    coordinates.value = { lat: d.lat, lon: d.lon };
    const label = d.label || "";
    locationLabel.value = isCoordOnlyLabel(label) ? "" : label;
    locationSearchError.value = "";
    liveWeatherType.value = WEATHERS.includes(d.weatherType) ? d.weatherType : "fog";
    liveTemperature.value =
      typeof d.temperatureC === "number" ? d.temperatureC : null;
    liveError.value = "";
    if (mode.value === "live") {
      active.value = liveWeatherType.value;
      source.value = "live";
    }
    return d;
  }

  function applyCoordinates(lat, lon, label = "") {
    coordinates.value = { lat, lon };
    locationLabel.value = label;
    locationSearchError.value = "";
  }

  async function resolveWeatherAt(lat, lon) {
    const payload = await fetchWeatherAt(lat, lon);
    return applyPayload(payload?.data);
  }

  async function setLocation(lat, lon, label) {
    liveLoading.value = true;
    locationSearchError.value = "";
    try {
      applyCoordinates(lat, lon, label || "正在识别城市…");
      await resolveWeatherAt(lat, lon);
    } catch (e) {
      liveError.value = e?.message || "无法获取实时天气";
      throw e;
    } finally {
      liveLoading.value = false;
    }
  }

  async function searchLocation(query) {
    locationSearching.value = true;
    locationSearchError.value = "";
    try {
      const payload = await searchWeatherPlaces(query);
      return payload?.data ?? [];
    } catch {
      locationSearchError.value = "搜索失败，请稍后重试";
      return [];
    } finally {
      locationSearching.value = false;
    }
  }

  async function tryIpLocation() {
    try {
      const payload = await fetchWeatherCurrent();
      applyPayload(payload?.data);
      return true;
    } catch {
      return false;
    }
  }

  function requestDeviceLocation() {
    if (!isSecureGeolocationContext()) {
      locationSearchError.value =
        "浏览器定位需使用 https:// 或 http://localhost:5173；当前将尝试 IP 定位，也可搜索城市";
      return tryIpLocation();
    }

    if (!navigator.geolocation) {
      locationSearchError.value = "当前浏览器不支持定位，正在尝试 IP 定位…";
      return tryIpLocation();
    }

    locationSearching.value = true;
    locationSearchError.value = "";

    return new Promise((resolve) => {
      navigator.geolocation.getCurrentPosition(
        async (pos) => {
          locationSearchError.value = "";
          try {
            await setLocation(pos.coords.latitude, pos.coords.longitude);
            resolve(true);
          } catch {
            locationSearchError.value = "已获取坐标，但天气服务暂不可用，请稍后重试或搜索城市";
            resolve(false);
          } finally {
            locationSearching.value = false;
          }
        },
        async (err) => {
          const ipOk = await tryIpLocation();
          locationSearching.value = false;
          if (!ipOk) {
            if (err.code === 1) {
              locationSearchError.value =
                "已拒绝定位权限，请允许定位、搜索城市，或改用 localhost 访问";
            } else {
              locationSearchError.value = "无法获取 GPS，请搜索城市或检查系统定位是否开启";
            }
          }
          resolve(ipOk);
        },
        { enableHighAccuracy: true, timeout: 15000, maximumAge: 60000 }
      );
    });
  }

  function customPresetFor(weather, id = CUSTOM_BACKGROUND_ID) {
    const custom = customByWeather.value[weather];
    if (!custom) return null;
    const { url, hint } = custom;
    return {
      id,
      label: id === UPLOADED_BACKGROUND_ID ? "已上传" : "上传",
      hint,
      webp: url,
      png: url,
      isCustom: true,
    };
  }

  function backgroundOptionsFor(weather, { includeUploadedPreset = false } = {}) {
    const list = [...(WEATHER_BACKGROUND_PRESETS[weather] || [])];
    if (includeUploadedPreset && customByWeather.value[weather]) {
      const uploaded = customPresetFor(weather, UPLOADED_BACKGROUND_ID);
      if (uploaded) list.push(uploaded);
    }
    return list;
  }

  function presetOptionsFor(weather) {
    const auth = useAuthStore();
    const isAdmin = auth.role === "ADMIN";
    return backgroundOptionsFor(weather, { includeUploadedPreset: isAdmin });
  }

  const activeBackgroundOptions = computed(() => presetOptionsFor(active.value));

  const activeBackgroundId = computed({
    get: () => backgroundIdByWeather.value[active.value],
    set: (id) => {
      backgroundIdByWeather.value = {
        ...backgroundIdByWeather.value,
        [active.value]: id,
      };
    },
  });

  const activeBackground = computed(() =>
    getBackgroundById(
      active.value,
      backgroundIdByWeather.value[active.value],
      customPresetFor(active.value),
      presetOverridesFor(active.value)
    )
  );

  const hasCustomActiveBackground = computed(
    () => !!customByWeather.value[active.value]
  );

  const modeLabel = computed(() =>
    mode.value === "live" ? "实时" : "自定义"
  );

  const liveWeatherLabel = computed(
    () => LABELS[liveWeatherType.value] || liveWeatherType.value
  );

  const activeWeatherLabel = computed(
    () => LABELS[active.value] || active.value
  );

  const liveStatusText = computed(() => {
    if (!hasLocation.value) return "请先设置位置";
    if (liveLoading.value) return "获取中…";
    if (liveError.value) return liveError.value;
    const temp =
      liveTemperature.value != null
        ? ` · ${Math.round(liveTemperature.value)}°C`
        : "";
    return `${liveWeatherLabel.value}${temp}`;
  });

  const badgeText = computed(() => {
    const name = LABELS[active.value] || active.value;
    return mode.value === "live" ? `${name} · 实时` : `${name} · 自定义`;
  });

  function setBackgroundForWeather(weather, id) {
    if (!WEATHERS.includes(weather)) return;
    if (isUploadedBackgroundId(id) && !customByWeather.value[weather]) return;
    const bg = getBackgroundById(
      weather,
      id,
      customPresetFor(weather),
      presetOverridesFor(weather)
    );
    if (!bg) return;
    backgroundIdByWeather.value = {
      ...backgroundIdByWeather.value,
      [weather]: bg.id,
    };
    saveBackgroundId(weather, bg.id);
    bgUploadError.value = "";
    persistVisitorPrefs();
  }

  function backgroundFor(weather) {
    return getBackgroundById(
      weather,
      backgroundIdByWeather.value[weather],
      customPresetFor(weather),
      presetOverridesFor(weather)
    );
  }

  async function uploadBackground(file, weather = active.value) {
    if (!WEATHERS.includes(weather)) return;
    const token = resolveAuthToken(() => useAuthStore().token);
    if (!token) {
      bgUploadError.value = "请先登录管理员账号后再上传全站背景";
      return;
    }
    bgUploading.value = true;
    bgUploadError.value = "";
    try {
      const mediaRes = await adminUploadMedia(file, token, `weather-${weather}`);
      const mediaId = mediaRes?.data?.id;
      if (!mediaId) {
        throw new Error("上传成功但未返回媒体 ID");
      }
      const res = await adminSetWeatherCustomBackground(weather, mediaId, token);
      applySiteBackgroundAssets(res?.data);
      const dimHint = await readImageDimensionsHint(file);
      if (dimHint && customByWeather.value[weather]) {
        customByWeather.value = {
          ...customByWeather.value,
          [weather]: {
            ...customByWeather.value[weather],
            hint: dimHint,
          },
        };
      }
      setBackgroundForWeather(weather, CUSTOM_BACKGROUND_ID);
      if (mode.value === "custom" && active.value !== weather) {
        setWeather(weather, { source: "preview" });
      }
    } catch (e) {
      bgUploadError.value = e?.message || "上传失败";
      throw e;
    } finally {
      bgUploading.value = false;
    }
  }

  async function removeCustomBackground(weather = active.value) {
    if (!WEATHERS.includes(weather)) return;
    const token = resolveAuthToken(() => useAuthStore().token);
    try {
      if (token) {
        const res = await adminClearWeatherCustomBackground(weather, token);
        applySiteBackgroundAssets(res?.data);
      } else {
        customByWeather.value = {
          ...customByWeather.value,
          [weather]: null,
        };
      }
    } catch {
      customByWeather.value = {
        ...customByWeather.value,
        [weather]: null,
      };
    }
    bgUploadError.value = "";
    if (isUploadedBackgroundId(backgroundIdByWeather.value[weather])) {
      const fallback = WEATHER_BACKGROUND_PRESETS[weather][0].id;
      setBackgroundForWeather(weather, fallback);
    }
  }

  function setWeather(type, opts = {}) {
    if (!WEATHERS.includes(type)) return;
    active.value = type;
    source.value =
      opts.source || (mode.value === "live" ? "live" : "preview");
    if (mode.value === "custom") {
      persistVisitorPrefs();
    }
    bgUploadError.value = "";
  }

  function setMode(nextMode) {
    if (nextMode !== "live" && nextMode !== "custom") return;
    mode.value = nextMode;
    persistVisitorPrefs();

    if (nextMode === "custom") {
      const type = WEATHERS.includes(active.value) ? active.value : "fog";
      setWeather(type, { source: "preview" });
      return;
    }

    applyLiveWeather(liveWeatherType.value);
    refreshLiveWeather();
  }

  function applyLiveWeather(type) {
    if (!WEATHERS.includes(type)) return;
    active.value = type;
    source.value = "live";
  }

  async function refreshLiveWeather() {
    if (!hasLocation.value) {
      liveError.value = "";
      liveLoading.value = false;
      return;
    }

    liveLoading.value = true;
    liveError.value = "";

    const { lat, lon } = coordinates.value;

    try {
      await resolveWeatherAt(lat, lon);
    } catch (e) {
      liveError.value = e?.message || "无法获取实时天气";
      liveWeatherType.value = "fog";
      if (mode.value === "live") {
        applyLiveWeather("fog");
      }
    } finally {
      liveLoading.value = false;
    }
  }

  function startLivePolling() {
    if (liveIntervalId != null) return;
    liveIntervalId = window.setInterval(() => {
      if (mode.value === "live" && hasLocation.value) refreshLiveWeather();
    }, 30 * 60 * 1000);
  }

  async function init() {
    if (initialized) return;
    initialized = true;

    let serverPrefs = null;
    try {
      const res = await fetchWeatherPreferences();
      serverPrefs = res?.data ?? null;
      applySiteBackgroundAssets(serverPrefs);
    } catch {
      /* 无全站自定义背景时继续 */
    }

    loadLocalVisitorPrefs(serverPrefs);

    try {
      await requestDeviceLocation();
    } catch {
      /* 访客可搜索城市或依赖 IP 回退 */
    }
    startLivePolling();
  }

  return {
    active,
    mode,
    source,
    manualOverride,
    isCustomMode,
    modeLabel,
    locationLabel,
    locationDisplay,
    hasLocation,
    locationSearching,
    locationSearchError,
    liveWeatherType,
    liveWeatherLabel,
    activeWeatherLabel,
    liveTemperature,
    liveStatusText,
    liveLoading,
    liveError,
    backgroundIdByWeather,
    customByWeather,
    activeBackgroundId,
    activeBackground,
    activeBackgroundOptions,
    hasCustomActiveBackground,
    bgUploading,
    bgUploadError,
    badgeText,
    setWeather,
    setMode,
    setBackgroundForWeather,
    backgroundFor,
    uploadBackground,
    removeCustomBackground,
    refreshLiveWeather,
    setLocation,
    searchLocation,
    requestDeviceLocation,
    init,
    syncSitePreferences: applySiteBackgroundAssets,
    LABELS,
  };
});
