const DEFAULT_ADMIN = {
  textColor: "#e8eaed",
  mutedColor: "#c4c8d0",
  fontSizeBase: "16px",
};

const DEFAULT_PUBLIC = {
  textColor: "#e8eaed",
  mutedColor: "#c4c8d0",
  fontSizeBase: "16px",
};

function normalizeScope(scope, defaults) {
  return {
    textColor: scope?.textColor?.trim() || defaults.textColor,
    mutedColor: scope?.mutedColor?.trim() || defaults.mutedColor,
    fontSizeBase: scope?.fontSizeBase?.trim() || defaults.fontSizeBase,
  };
}

export function normalizeSiteTheme(theme) {
  return {
    admin: normalizeScope(theme?.admin, DEFAULT_ADMIN),
    public: normalizeScope(theme?.public ?? theme?.publicTheme, DEFAULT_PUBLIC),
  };
}

/** @param {"admin"|"public"} scope */
export function applySiteTheme(scope, theme) {
  if (typeof document === "undefined") return;
  const normalized = normalizeSiteTheme(theme);
  const active = scope === "admin" ? normalized.admin : normalized.public;
  const root = document.documentElement;

  if (scope === "admin") {
    root.style.setProperty("--admin-text", active.textColor);
    root.style.setProperty("--admin-muted", active.mutedColor);
    root.style.setProperty("--admin-font-size", active.fontSizeBase);
    return;
  }

  root.style.setProperty("--text", active.textColor);
  root.style.setProperty("--muted", active.mutedColor);
  root.style.setProperty("--font-size-base", active.fontSizeBase);
}
