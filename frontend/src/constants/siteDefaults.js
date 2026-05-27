/** 导航模块定义（id 固定，管理端只改文案与显隐） */
export const NAV_MODULE_DEFS = [
  { id: "home", defaultLabel: "首页", path: "/", routeName: "home" },
  { id: "writing", defaultLabel: "日志", path: "/writing", routeName: "writing" },
  { id: "work", defaultLabel: "作品", path: "/work", routeName: "work" },
  { id: "lab", defaultLabel: "实验室", path: "/lab", routeName: "lab" },
  { id: "contact", defaultLabel: "联系", path: "/contact", routeName: "contact" },
];

export const DEFAULT_HOME = {
  heroEyebrow: "你好，我是",
  heroQuote: "在持续下雨的互联网里，我记录还没被遗忘的东西。",
  heroMotto: "代码是我在这个世界留下的痕迹。",
  primaryCta: { label: "查看作品", path: "/work" },
  secondaryCta: { label: "阅读日志", path: "/writing" },
  recentLogs: { title: "最近日志", linkLabel: "查看全部", limit: 3 },
  featuredWorks: { title: "精选作品", linkLabel: "查看全部", limit: 2 },
  availableLabel: "可合作",
};

export function mergeNavModules(serverModules = []) {
  const byId = new Map((serverModules ?? []).map((m) => [m.id, m]));
  return NAV_MODULE_DEFS.map((def, index) => {
    const row = byId.get(def.id);
    return {
      id: def.id,
      label: row?.label?.trim() || def.defaultLabel,
      path: def.path,
      routeName: def.routeName,
      enabled: row?.enabled !== false,
      order: row?.order ?? index,
    };
  }).sort((a, b) => a.order - b.order);
}

export function mergeHome(serverHome) {
  const h = serverHome ?? {};
  return {
    heroEyebrow: h.heroEyebrow?.trim() || DEFAULT_HOME.heroEyebrow,
    heroQuote: h.heroQuote?.trim() || DEFAULT_HOME.heroQuote,
    heroMotto: h.heroMotto?.trim() || DEFAULT_HOME.heroMotto,
    primaryCta: {
      label: h.primaryCta?.label?.trim() || DEFAULT_HOME.primaryCta.label,
      path: h.primaryCta?.path?.trim() || DEFAULT_HOME.primaryCta.path,
    },
    secondaryCta: {
      label: h.secondaryCta?.label?.trim() || DEFAULT_HOME.secondaryCta.label,
      path: h.secondaryCta?.path?.trim() || DEFAULT_HOME.secondaryCta.path,
    },
    recentLogs: {
      title: h.recentLogs?.title?.trim() || DEFAULT_HOME.recentLogs.title,
      linkLabel: h.recentLogs?.linkLabel?.trim() || DEFAULT_HOME.recentLogs.linkLabel,
      limit: clampLimit(h.recentLogs?.limit, DEFAULT_HOME.recentLogs.limit),
    },
    featuredWorks: {
      title: h.featuredWorks?.title?.trim() || DEFAULT_HOME.featuredWorks.title,
      linkLabel: h.featuredWorks?.linkLabel?.trim() || DEFAULT_HOME.featuredWorks.linkLabel,
      limit: clampLimit(h.featuredWorks?.limit, DEFAULT_HOME.featuredWorks.limit),
    },
    availableLabel: h.availableLabel?.trim() || DEFAULT_HOME.availableLabel,
  };
}

function clampLimit(value, fallback) {
  const n = Number(value);
  if (!Number.isFinite(n)) return fallback;
  return Math.min(12, Math.max(1, Math.round(n)));
}
