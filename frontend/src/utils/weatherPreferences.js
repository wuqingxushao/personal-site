const STORAGE_KEY = "site-weather-prefs";

/** 本机 Windows GPS 确认的默认坐标（非运营商 IP 定位） */
export const DEFAULT_LOCATION = {
  lat: 35.40745,
  lon: 116.435644,
  label: "",
};

const DEFAULT_PREFS = {
  mode: "live",
  customWeather: "fog",
  location: null,
};

function parseLocation(raw) {
  if (!raw || typeof raw !== "object") return null;
  const lat = Number(raw.lat);
  const lon = Number(raw.lon);
  if (!Number.isFinite(lat) || !Number.isFinite(lon)) return null;
  const label = typeof raw.label === "string" ? raw.label.trim() : "";
  return { lat, lon, label };
}

export function loadWeatherPreferences() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return { ...DEFAULT_PREFS, location: null };
    const parsed = JSON.parse(raw);
    const customWeather =
      typeof parsed.customWeather === "string"
        ? parsed.customWeather
        : DEFAULT_PREFS.customWeather;
    return {
      mode: parsed.mode === "custom" ? "custom" : "live",
      customWeather,
      location: null,
    };
  } catch {
    return { ...DEFAULT_PREFS, location: null };
  }
}

/** 仅保存本机 UI 偏好（模式/预览天气），不保存位置——位置每次打开用 GPS */
export function saveWeatherPreferences(prefs) {
  try {
    const payload = {
      mode: prefs.mode === "custom" ? "custom" : "live",
      customWeather: prefs.customWeather,
    };
    localStorage.setItem(STORAGE_KEY, JSON.stringify(payload));
  } catch {
    /* ignore quota / private mode */
  }
}
