import { defineStore } from "pinia";
import { ref, computed } from "vue";
import { fetchSite, fetchAbout } from "@/api/public";

const DEFAULT_NAV = [
  { id: "home", label: "首页", path: "/", routeName: "home", enabled: true, order: 0 },
  { id: "writing", label: "日志", path: "/writing", routeName: "writing", enabled: true, order: 1 },
  { id: "work", label: "作品", path: "/work", routeName: "work", enabled: true, order: 2 },
  { id: "lab", label: "实验室", path: "/lab", routeName: "lab", enabled: true, order: 3 },
  { id: "contact", label: "联系", path: "/contact", routeName: "contact", enabled: true, order: 4 },
];

export const useSiteContentStore = defineStore("siteContent", () => {
  const site = ref(null);
  const about = ref(null);
  const siteLoading = ref(false);
  const aboutLoading = ref(false);

  let siteTask = null;
  let aboutTask = null;

  const navModules = computed(() => {
    const list = site.value?.navModules;
    if (!list?.length) return DEFAULT_NAV;
    return [...list]
      .filter((m) => m.enabled !== false)
      .sort((a, b) => (a.order ?? 0) - (b.order ?? 0));
  });

  function invalidateSite() {
    site.value = null;
    siteTask = null;
  }

  async function loadSite() {
    if (site.value) return site.value;
    if (!siteTask) {
      siteLoading.value = true;
      siteTask = fetchSite()
        .then((res) => {
          site.value = res.data;
          return site.value;
        })
        .catch((err) => {
          siteTask = null;
          throw err;
        })
        .finally(() => {
          siteLoading.value = false;
        });
    }
    return siteTask;
  }

  async function loadAbout() {
    if (about.value) return about.value;
    if (!aboutTask) {
      aboutLoading.value = true;
      aboutTask = fetchAbout()
        .then((res) => {
          about.value = res.data;
          return about.value;
        })
        .catch((err) => {
          aboutTask = null;
          throw err;
        })
        .finally(() => {
          aboutLoading.value = false;
        });
    }
    return aboutTask;
  }

  return {
    site,
    about,
    navModules,
    siteLoading,
    aboutLoading,
    loadSite,
    loadAbout,
    invalidateSite,
  };
});
