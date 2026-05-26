import { defineStore } from "pinia";

import { ref, computed } from "vue";

import {

  RAIN_BACKGROUNDS,

  getRainBackgroundById,

  loadRainBackgroundId,

  saveRainBackgroundId,

  CUSTOM_RAIN_ID,

} from "@/data/rainBackgrounds";

import {

  loadCustomRainFromDb,

  saveCustomRainFile,

  clearCustomRainFromDb,

} from "@/utils/customRainBackground";



export const WEATHERS = ["rain", "snow", "clear", "fog"];



const LABELS = { rain: "雨", snow: "雪", clear: "晴", fog: "雾" };



const DEFAULT_LAT = 31.2304;

const DEFAULT_LON = 121.4737;



export function mapWeatherCode(code) {

  if (code === 0) return "clear";

  if (code >= 1 && code <= 3) return "clear";

  if (code >= 45 && code <= 48) return "fog";

  if (code >= 51 && code <= 67) return "fog";

  if (code >= 71 && code <= 77) return "snow";

  if (code >= 80 && code <= 82) return "rain";

  if (code >= 85 && code <= 86) return "snow";

  if (code >= 95 && code <= 99) return "rain";

  return "fog";

}



export const useWeatherStore = defineStore("weather", () => {

  const active = ref("fog");

  const source = ref("preview");

  const manualOverride = ref(false);

  const rainBackgroundId = ref(loadRainBackgroundId());

  const customRain = ref(null);

  const rainUploading = ref(false);

  const rainUploadError = ref("");



  const hasCustomRain = computed(() => !!customRain.value);



  const customRainPreset = computed(() => {

    if (!customRain.value) return null;

    const { url, hint } = customRain.value;

    return {

      id: CUSTOM_RAIN_ID,

      label: "上传",

      hint,

      webp: url,

      png: url,

      isCustom: true,

    };

  });



  const rainBackgroundOptions = computed(() => {

    const list = [...RAIN_BACKGROUNDS];

    if (customRainPreset.value) list.push(customRainPreset.value);

    return list;

  });



  const rainBackground = computed(() =>

    getRainBackgroundById(rainBackgroundId.value, customRainPreset.value)

  );



  const badgeText = computed(() => {

    const name = LABELS[active.value] || active.value;

    const base = source.value === "live" ? `${name} · 实时` : `${name} · 预览`;

    if (active.value !== "rain") return base;

    return `${base} · ${rainBackground.value.label}`;

  });



  function setRainBackground(id) {

    if (id === CUSTOM_RAIN_ID && !customRain.value) return;

    const bg = getRainBackgroundById(id, customRainPreset.value);

    if (!bg) return;

    rainBackgroundId.value = bg.id;

    saveRainBackgroundId(bg.id);

    rainUploadError.value = "";

  }



  async function restoreCustomRain() {

    try {

      const saved = await loadCustomRainFromDb();

      if (!saved) {

        if (rainBackgroundId.value === CUSTOM_RAIN_ID) {

          rainBackgroundId.value = RAIN_BACKGROUNDS[0].id;

          saveRainBackgroundId(rainBackgroundId.value);

        }

        return;

      }

      customRain.value = saved;

      if (loadRainBackgroundId() === CUSTOM_RAIN_ID) {

        rainBackgroundId.value = CUSTOM_RAIN_ID;

      }

    } catch {

      customRain.value = null;

    }

  }



  async function uploadRainBackground(file) {

    rainUploading.value = true;

    rainUploadError.value = "";

    try {

      const saved = await saveCustomRainFile(file);

      customRain.value = saved;

      rainBackgroundId.value = CUSTOM_RAIN_ID;

      saveRainBackgroundId(CUSTOM_RAIN_ID);

      if (active.value !== "rain") {

        setWeather("rain", { manual: true, source: "preview" });

      }

    } catch (e) {

      rainUploadError.value = e?.message || "上传失败";

      throw e;

    } finally {

      rainUploading.value = false;

    }

  }



  async function removeCustomRainBackground() {

    await clearCustomRainFromDb();

    customRain.value = null;

    rainUploadError.value = "";

    if (rainBackgroundId.value === CUSTOM_RAIN_ID) {

      rainBackgroundId.value = RAIN_BACKGROUNDS[0].id;

      saveRainBackgroundId(rainBackgroundId.value);

    }

  }



  function setWeather(type, opts = {}) {

    if (!WEATHERS.includes(type)) return;

    active.value = type;

    source.value = opts.source || "preview";

    if (opts.manual) manualOverride.value = true;

  }



  async function fetchLiveWeather(lat, lon) {

    const url = new URL("https://api.open-meteo.com/v1/forecast");

    url.searchParams.set("latitude", String(lat));

    url.searchParams.set("longitude", String(lon));

    url.searchParams.set("current", "weather_code");

    url.searchParams.set("timezone", "auto");



    const res = await fetch(url.toString());

    if (!res.ok) throw new Error("weather fetch failed");

    const data = await res.json();

    const code = data?.current?.weather_code;

    if (typeof code !== "number") throw new Error("no weather code");

    return mapWeatherCode(code);

  }



  function loadLiveWeather() {

    const apply = (lat, lon) => {

      fetchLiveWeather(lat, lon)

        .then((type) => {

          if (!manualOverride.value) setWeather(type, { source: "live" });

        })

        .catch(() => {

          if (!manualOverride.value) setWeather("fog", { source: "live" });

        });

    };



    if (!navigator.geolocation) {

      apply(DEFAULT_LAT, DEFAULT_LON);

      return;

    }



    navigator.geolocation.getCurrentPosition(

      (pos) => apply(pos.coords.latitude, pos.coords.longitude),

      () => apply(DEFAULT_LAT, DEFAULT_LON),

      { timeout: 8000, maximumAge: 600000 }

    );

  }



  function init() {

    restoreCustomRain();

    setWeather("fog", { source: "preview" });

    loadLiveWeather();

    window.setInterval(() => {

      if (!manualOverride.value) loadLiveWeather();

    }, 30 * 60 * 1000);

  }



  return {

    active,

    source,

    manualOverride,

    rainBackgroundId,

    rainBackground,

    rainBackgroundOptions,

    hasCustomRain,

    customRain,

    rainUploading,

    rainUploadError,

    badgeText,

    setWeather,

    setRainBackground,

    uploadRainBackground,

    removeCustomRainBackground,

    init,

  };

});


