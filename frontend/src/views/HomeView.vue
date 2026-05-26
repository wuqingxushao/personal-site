<script setup>
import { computed } from "vue";
import { site, about, projects, posts } from "@/data/mock";
import GlassFeaturePanel from "@/components/GlassFeaturePanel.vue";
import WeatherTabs from "@/components/WeatherTabs.vue";

const featuredWorks = computed(() =>
  projects.filter((p) => p.type === "work" && p.featured).slice(0, 3)
);
const latestPosts = computed(() =>
  [...posts].sort((a, b) => b.date.localeCompare(a.date)).slice(0, 3)
);

function formatViews(n) {
  return n >= 1000 ? `${(n / 1000).toFixed(1)}k` : String(n);
}
</script>

<template>
  <div class="landing">
    <section class="hero">
      <div class="container">
        <p v-if="site.available" class="status-pill">可合作</p>
        <h1 class="hero-title">{{ site.name }}</h1>
        <p class="hero-sub">{{ site.tagline }}</p>
        <RouterLink class="btn-explore" to="/work">
          探索更多
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" aria-hidden="true">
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

    <GlassFeaturePanel>
      <WeatherTabs />
    </GlassFeaturePanel>

    <section class="content-glass section">
      <div class="container">
        <div class="section-head">
          <h2>精选作品</h2>
          <RouterLink to="/work">全部 →</RouterLink>
        </div>
        <RouterLink
          v-for="(p, i) in featuredWorks"
          :key="p.slug"
          :to="`/work/${p.slug}`"
          class="list-row"
        >
          <span class="list-index">{{ String(i + 1).padStart(2, "0") }}</span>
          <div>
            <h3 class="list-title">{{ p.title }}</h3>
            <p class="list-meta">{{ p.summary }}</p>
          </div>
          <div class="list-end">
            <span class="view-count">{{ formatViews(p.viewCount) }} 次浏览</span>
            <div class="list-tags">
              <span v-for="t in p.tags" :key="t" class="tag">{{ t }}</span>
            </div>
          </div>
        </RouterLink>
      </div>
    </section>

    <section class="content-glass section">
      <div class="container">
        <div class="section-head">
          <h2>最新日志</h2>
          <RouterLink to="/writing">全部 →</RouterLink>
        </div>
        <RouterLink
          v-for="post in latestPosts"
          :key="post.slug"
          :to="`/writing/${post.slug}`"
          class="list-row list-row--simple"
        >
          <span class="list-index">{{ post.date.slice(5) }}</span>
          <div>
            <h3 class="list-title">{{ post.title }}</h3>
            <p class="list-meta">
              阅读 {{ post.readingMinutes }} 分钟 · {{ formatViews(post.viewCount) }} 次浏览
            </p>
          </div>
        </RouterLink>
      </div>
    </section>

    <section id="about" class="content-glass section about-section">
      <div class="container">
        <h2 class="section-title-serif">关于我</h2>
        <p class="about-bio">{{ about.bio }}</p>
        <ul class="timeline">
          <li v-for="ev in about.timeline" :key="ev.title">
            <span class="timeline-range">{{ ev.start }} — {{ ev.end }}</span>
            <span>{{ ev.title }}</span>
          </li>
        </ul>
        <div class="skills">
          <div v-for="group in about.skills" :key="group.category" class="skill-group">
            <h3>{{ group.category }}</h3>
            <div class="skill-dots">
              <span v-for="s in group.items" :key="s" class="tag">{{ s }}</span>
            </div>
          </div>
        </div>
        <a v-if="about.resumeUrl" class="btn-explore btn-explore--sm" :href="about.resumeUrl">
          下载简历
        </a>
      </div>
    </section>
  </div>
</template>
