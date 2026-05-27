<script setup>
import { computed, onMounted, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { storeToRefs } from "pinia";
import { useAuthStore } from "@/stores/auth";
import { adminGetSite, adminListMessages } from "@/api/admin";
import HeaderMenu from "@/components/HeaderMenu.vue";
import { applySiteTheme } from "@/utils/siteTheme";
import "@/styles/admin.css";

const router = useRouter();
const route = useRoute();
const auth = useAuthStore();
const { token } = storeToRefs(auth);

const unreadCount = ref(0);

const nav = [
  { to: "/admin", label: "概览", name: "admin-dashboard" },
  { to: "/admin/posts", label: "文章", name: "admin-posts", match: ["admin-post-edit"] },
  { to: "/admin/projects", label: "项目", name: "admin-projects", match: ["admin-project-edit"] },
  { to: "/admin/about", label: "关于", name: "admin-about" },
  { to: "/admin/site", label: "站点设置", name: "admin-site" },
  { to: "/admin/weather", label: "天气", name: "admin-weather" },
  { to: "/admin/messages", label: "留言", name: "admin-messages", badge: true },
  { to: "/admin/media", label: "媒体", name: "admin-media" },
  { to: "/admin/users", label: "账号", name: "admin-users" },
  { to: "/admin/api-logs", label: "API 日志", name: "admin-api-logs" },
];

const breadcrumbLabel = computed(() => route.meta.adminLabel ?? "概览");

function isNavActive(item) {
  const name = route.name;
  if (name === item.name) return true;
  return item.match?.includes(name) ?? false;
}

async function loadUnread() {
  if (!token.value) return;
  try {
    const res = await adminListMessages(token.value);
    const list = res.data ?? [];
    unreadCount.value = list.filter((m) => m.status !== "read").length;
  } catch {
    unreadCount.value = 0;
  }
}

async function loadAdminTheme() {
  if (!token.value) return;
  try {
    const res = await adminGetSite(token.value);
    applySiteTheme("admin", res.data?.theme);
  } catch {
    applySiteTheme("admin", null);
  }
}

onMounted(() => {
  auth.refreshProfile().catch(() => {
    auth.logout();
    router.replace({ name: "login", query: { redirect: "/admin" } });
  });
  loadUnread();
  loadAdminTheme();
});

watch(token, () => {
  loadAdminTheme();
});

watch(
  () => route.name,
  () => {
    loadUnread();
  }
);
</script>

<template>
  <div class="admin-shell">
    <header class="site-header admin-header">
      <div class="container header-inner admin-header-inner">
        <RouterLink class="brand-mark" to="/admin" aria-label="管理概览">
          <span class="brand-bar" />
          <span class="brand-bar" />
          <span class="brand-slash">/</span>
        </RouterLink>

        <nav class="nav-center" aria-label="管理导航">
          <ul class="nav-links">
            <li v-for="item in nav" :key="item.to">
              <RouterLink :to="item.to" :class="{ 'is-active': isNavActive(item) }">
                {{ item.label }}
                <span
                  v-if="item.badge && unreadCount > 0"
                  class="admin-nav-badge"
                  :title="`${unreadCount} 条未读`"
                >
                  {{ unreadCount > 99 ? "99+" : unreadCount }}
                </span>
              </RouterLink>
            </li>
          </ul>
        </nav>

        <div class="header-actions">
          <HeaderMenu variant="admin" />
        </div>
      </div>
    </header>

    <div class="admin-main-wrap">
      <div class="container page-inner admin-main">
        <nav class="admin-breadcrumb" aria-label="面包屑">
          <RouterLink to="/admin">管理中心</RouterLink>
          <span class="admin-breadcrumb-sep">/</span>
          <span class="admin-breadcrumb-current">{{ breadcrumbLabel }}</span>
        </nav>

        <RouterView v-slot="{ Component }">
          <Transition name="fade" mode="out-in">
            <component :is="Component" class="admin-page" @messages-updated="loadUnread" />
          </Transition>
        </RouterView>
      </div>
    </div>
  </div>
</template>
