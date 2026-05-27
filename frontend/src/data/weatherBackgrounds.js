/** 各天气档位背景预设（预览 / 测试） */

export const WEATHERS = ["rain", "snow", "clear", "fog"];

export const CUSTOM_BACKGROUND_ID = "custom";

/** 全站管理员上传的背景（预设区展示，仅管理员可选） */
export const UPLOADED_BACKGROUND_ID = "uploaded";

const STORAGE_KEY = "personal-site-weather-bg";

function presetsFor(weather) {
  const base = `/assets/backgrounds/bg-${weather}`;
  const uhd = `/assets/backgrounds/uhd/bg-${weather}`;
  return [
    {
      id: "uhd-full",
      label: "5K全幅",
      hint: "5120×3413",
      webp: `${uhd}.webp`,
      png: `${uhd}.png`,
    },
    {
      id: "clean",
      label: "柔和",
      hint: "1536 净版",
      webp: null,
      png: `${base}-clean.png`,
    },
  ];
}

const REMOVED_PRESET_IDS = new Set(["ultrawide", "uhd-ultrawide"]);

export const WEATHER_BACKGROUND_PRESETS = {
  rain: presetsFor("rain"),
  snow: presetsFor("snow"),
  clear: presetsFor("clear"),
  fog: presetsFor("fog"),
};

export function isUploadedBackgroundId(id) {
  return id === CUSTOM_BACKGROUND_ID || id === UPLOADED_BACKGROUND_ID;
}

export function getBackgroundById(weather, id, customBg = null, presetOverrides = null) {
  const list = WEATHER_BACKGROUND_PRESETS[weather];
  if (!list) return null;
  if (isUploadedBackgroundId(id) && customBg) return customBg;
  const base = list.find((b) => b.id === id) ?? list[0];
  const overrideUrl = presetOverrides?.[id]?.url ?? presetOverrides?.[id];
  if (!overrideUrl) return base;
  const url = typeof overrideUrl === "string" ? overrideUrl : overrideUrl.url;
  if (!url) return base;
  return { ...base, webp: url, png: url, isPresetOverride: true };
}

export function loadBackgroundIds() {
  const defaults = {
    rain: WEATHER_BACKGROUND_PRESETS.rain[0].id,
    snow: WEATHER_BACKGROUND_PRESETS.snow[0].id,
    clear: WEATHER_BACKGROUND_PRESETS.clear[0].id,
    fog: WEATHER_BACKGROUND_PRESETS.fog[0].id,
  };
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return defaults;
    const saved = JSON.parse(raw);
    const out = { ...defaults };
    for (const weather of Object.keys(defaults)) {
      const id = saved[weather];
      const presetValid =
        !REMOVED_PRESET_IDS.has(id) &&
        WEATHER_BACKGROUND_PRESETS[weather].some((b) => b.id === id);
      if (isUploadedBackgroundId(id) || presetValid) out[weather] = id;
    }
    return out;
  } catch {
    return defaults;
  }
}

export function saveBackgroundId(weather, id) {
  try {
    const current = loadBackgroundIds();
    current[weather] = id;
    localStorage.setItem(STORAGE_KEY, JSON.stringify(current));
  } catch {
    /* ignore */
  }
}

export function backgroundToLayerStyle(bg) {
  if (!bg) return undefined;
  const webp = bg.webp ? `url("${bg.webp}")` : null;
  const png = bg.png ? `url("${bg.png}")` : null;
  if (webp && png) return { backgroundImage: `${png}, ${webp}` };
  if (webp) return { backgroundImage: webp };
  if (png) return { backgroundImage: png };
  return undefined;
}
