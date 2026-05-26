import { CUSTOM_RAIN_ID } from "@/utils/customRainBackground";

/** 雨天背景候选（预览 / 测试用） */
export const RAIN_BACKGROUNDS = [
  {
    id: "ultrawide",
    label: "超宽",
    hint: "3840×1440",
    webp: "/assets/backgrounds/bg-rain.webp",
    png: "/assets/backgrounds/bg-rain.png",
  },
  {
    id: "uhd-ultrawide",
    label: "超宽·源",
    hint: "21:9 备份",
    webp: "/assets/backgrounds/uhd/bg-rain-21x9.webp",
    png: "/assets/backgrounds/uhd/bg-rain-21x9.png",
  },
  {
    id: "uhd-full",
    label: "5K全幅",
    hint: "5120×3413",
    webp: "/assets/backgrounds/uhd/bg-rain.webp",
    png: "/assets/backgrounds/uhd/bg-rain.png",
  },
  {
    id: "clean",
    label: "柔和",
    hint: "1536 净版",
    webp: null,
    png: "/assets/backgrounds/bg-rain-clean.png",
  },
];

const STORAGE_KEY = "personal-site-rain-bg";

export { CUSTOM_RAIN_ID };

export function getRainBackgroundById(id, customBg = null) {
  if (id === CUSTOM_RAIN_ID && customBg) return customBg;
  return RAIN_BACKGROUNDS.find((b) => b.id === id) ?? RAIN_BACKGROUNDS[0];
}

export function loadRainBackgroundId() {
  try {
    const saved = localStorage.getItem(STORAGE_KEY);
    if (
      saved &&
      (saved === CUSTOM_RAIN_ID ||
        RAIN_BACKGROUNDS.some((b) => b.id === saved))
    ) {
      return saved;
    }
  } catch {
    /* ignore */
  }
  return RAIN_BACKGROUNDS[0].id;
}

export function saveRainBackgroundId(id) {
  try {
    localStorage.setItem(STORAGE_KEY, id);
  } catch {
    /* ignore */
  }
}
