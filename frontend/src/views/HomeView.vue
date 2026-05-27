<script setup>
import { ref, computed, onMounted, onUnmounted } from "vue";
import { storeToRefs } from "pinia";
import { useSiteContentStore } from "@/stores/siteContent";
import { useWeatherStore } from "@/stores/weather";
import { fetchPosts, fetchProjects } from "@/api/public";
import { mediaUrl } from "@/utils/mediaUrl";
import { mergeHome } from "@/constants/siteDefaults";

const siteStore = useSiteContentStore();
const weather = useWeatherStore();
const {
  locationDisplay,
  liveTemperature,
  liveWeatherLabel,
  hasLocation,
} = storeToRefs(weather);

const loadError = ref("");
const posts = ref([]);
const projects = ref([]);
const now = ref(new Date());
let clockTimer = null;

const site = computed(() => siteStore.site);
const home = computed(() => mergeHome(site.value?.home));

const recentPosts = computed(() => {
  const limit = home.value.recentLogs.limit;
  return [...posts.value]
    .sort((a, b) => String(b.date).localeCompare(String(a.date)))
    .slice(0, limit);
});

const featuredWorks = computed(() => {
  const featured = projects.value.filter((p) => p.featured);
  const list = featured.length ? featured : projects.value;
  return list.slice(0, home.value.featuredWorks.limit);
});

const clockText = computed(() =>
  now.value.toLocaleTimeString("zh-CN", { hour: "2-digit", minute: "2-digit", hour12: false })
);

const locationText = computed(() => {
  const label = String(locationDisplay.value || "").trim();
  if (!label || label === "未设置") return "未设置";
  return label.split("·")[0]?.trim() || label;
});

const weatherText = computed(() => {
  if (!hasLocation.value) return "—";
  const temp =
    liveTemperature.value != null ? ` / ${Math.round(liveTemperature.value)}°C` : "";
  return `${liveWeatherLabel.value}${temp}`;
});

const socialLinks = computed(() => {
  const links = [...(site.value?.social ?? [])];
  if (site.value?.email) {
    links.push({ label: "Email", href: `mailto:${site.value.email}` });
  }
  return links;
});

function formatPostDate(date) {
  if (!date) return "";
  const d = new Date(date);
  if (Number.isNaN(d.getTime())) return date.slice(0, 10);
  return d.toLocaleDateString("zh-CN", { year: "numeric", month: "2-digit", day: "2-digit" });
}

function formatViews(n) {
  if (n >= 1000) return `${(n / 1000).toFixed(1)}k`;
  return String(n ?? 0);
}

onMounted(async () => {
  clockTimer = window.setInterval(() => {
    now.value = new Date();
  }, 30_000);

  try {
    await Promise.all([
      siteStore.loadSite(),
      weather.refreshLiveWeather(),
      fetchPosts({ page: 1, size: 12 }).then((res) => {
        posts.value = res.data ?? [];
      }),
      fetchProjects({ type: "work", page: 1, size: 12 }).then((res) => {
        projects.value = (res.data ?? []).filter((p) => p.type === "work");
      }),
    ]);
  } catch (e) {
    loadError.value = e?.message ?? "内容加载失败";
  }
});

onUnmounted(() => {
  if (clockTimer) window.clearInterval(clockTimer);
});
</script>

<template>
  <div class="landing home-landing">
    <p v-if="loadError" class="home-shell landing__error">{{ loadError }}</p>

    <div v-if="site" class="home-shell home-stage">
      <section class="home-hero" aria-label="简介">
        <p class="home-hero__eyebrow">
          <span>{{ home.heroEyebrow }}</span>
          <svg width="14" height="14" viewBox="0 0 24 24" fill="none" aria-hidden="true">
            <path
              d="M5 12h14M13 6l6 6-6 6"
              stroke="currentColor"
              stroke-width="1.5"
              stroke-linecap="round"
              stroke-linejoin="round"
            />
          </svg>
        </p>

        <h1 class="home-hero__title">{{ site.name }}</h1>
        <p class="home-hero__tagline">{{ site.tagline }}</p>

        <blockquote class="home-hero__quote">
          <span class="home-hero__quote-mark" aria-hidden="true">「</span>
          <p>{{ home.heroQuote }}</p>
        </blockquote>

        <div class="home-hero__actions">
          <RouterLink class="home-btn home-btn--primary" :to="home.primaryCta.path">
            {{ home.primaryCta.label }}
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" aria-hidden="true">
              <path
                d="M5 12h14M13 6l6 6-6 6"
                stroke="currentColor"
                stroke-width="1.5"
                stroke-linecap="round"
                stroke-linejoin="round"
              />
            </svg>
          </RouterLink>
          <RouterLink class="home-btn home-btn--ghost" :to="home.secondaryCta.path">
            {{ home.secondaryCta.label }}
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" aria-hidden="true">
              <path
                d="M5 12h14M13 6l6 6-6 6"
                stroke="currentColor"
                stroke-width="1.5"
                stroke-linecap="round"
                stroke-linejoin="round"
              />
            </svg>
          </RouterLink>
        </div>
      </section>

      <aside class="home-rail" aria-label="最新内容">
      <section class="home-card">
        <header class="home-card__head">
          <h2>{{ home.recentLogs.title }}</h2>
          <RouterLink to="/writing">{{ home.recentLogs.linkLabel }} →</RouterLink>
        </header>
        <ul v-if="recentPosts.length" class="home-card__list">
          <li v-for="post in recentPosts" :key="post.slug">
            <RouterLink :to="`/writing/${post.slug}`" class="home-card__row">
              <span class="home-card__row-title">{{ post.title }}</span>
              <span class="home-card__row-meta">{{ formatPostDate(post.date) }}</span>
            </RouterLink>
          </li>
        </ul>
        <p v-else class="home-card__empty">暂无日志</p>
      </section>

      <section class="home-card">
        <header class="home-card__head">
          <h2>{{ home.featuredWorks.title }}</h2>
          <RouterLink to="/work">{{ home.featuredWorks.linkLabel }} →</RouterLink>
        </header>
        <ul v-if="featuredWorks.length" class="home-card__list home-card__list--works">
          <li v-for="project in featuredWorks" :key="project.slug">
            <RouterLink :to="`/work/${project.slug}`" class="home-card__work">
              <div
                v-if="project.cover"
                class="home-card__thumb has-cover"
                :style="{ backgroundImage: `url(${mediaUrl(project.cover)})` }"
              />
              <div class="home-card__work-body">
                <span class="home-card__row-title">{{ project.title }}</span>
                <span class="home-card__row-meta">{{ project.summary }}</span>
                <span class="home-card__row-foot">{{ formatViews(project.viewCount) }} 浏览</span>
              </div>
            </RouterLink>
          </li>
        </ul>
        <p v-else class="home-card__empty">暂无作品</p>
      </section>
      </aside>
    </div>

    <div v-if="site" class="home-shell home-bottom">
      <div class="home-dock" aria-label="状态信息">
      <div class="home-dock__item">
        <svg class="home-dock__icon" viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path
            d="M12 21s6-5.2 6-10a6 6 0 1 0-12 0c0 4.8 6 10 6 10Z"
            stroke="currentColor"
            stroke-width="1.4"
          />
          <circle cx="12" cy="11" r="2" fill="currentColor" />
        </svg>
        <span class="home-dock__label">位置</span>
        <span class="home-dock__value">{{ locationText }}</span>
      </div>
      <div class="home-dock__item">
        <svg class="home-dock__icon" viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <circle cx="12" cy="12" r="8.5" stroke="currentColor" stroke-width="1.4" />
          <path d="M12 7v5l3 2" stroke="currentColor" stroke-width="1.4" stroke-linecap="round" />
        </svg>
        <span class="home-dock__label">时间</span>
        <span class="home-dock__value">{{ clockText }}</span>
      </div>
      <div class="home-dock__item">
        <svg class="home-dock__icon" viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path
            d="M7 18c2.5-1 4-3.5 4-6.5S9.5 5 7 5 3 8.5 3 11.5 4.5 17 7 18Z"
            stroke="currentColor"
            stroke-width="1.4"
          />
          <path
            d="M17 16c2-1 3-3 3-5s-2-5-5-5-2 3.5-2 5 1 4 4 5Z"
            stroke="currentColor"
            stroke-width="1.4"
          />
        </svg>
        <span class="home-dock__label">天气</span>
        <span class="home-dock__value">{{ weatherText }}</span>
      </div>
    </div>

      <p class="home-motto" aria-label="座右铭">
        <span class="home-motto__corner home-motto__corner--tl" aria-hidden="true">⌜</span>
        <span class="home-motto__text">{{ home.heroMotto }}</span>
        <span class="home-motto__corner home-motto__corner--br" aria-hidden="true">⌟</span>
      </p>

      <footer class="home-foot">
      <span class="home-foot__copy">© {{ new Date().getFullYear() }} {{ site.name }}</span>
      <nav v-if="socialLinks.length" class="home-foot__social" aria-label="社交链接">
        <a
          v-for="link in socialLinks"
          :key="`${link.label}-${link.href}`"
          :href="link.href"
          target="_blank"
          rel="noopener noreferrer"
          :title="link.label"
        >
          {{ link.label }}
        </a>
      </nav>
      </footer>
    </div>
  </div>
</template>
