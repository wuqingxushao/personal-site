import { createRouter, createWebHistory } from "vue-router";
import { useAuthStore } from "@/stores/auth";

const routes = [
  {
    path: "/",
    name: "home",
    component: () => import("@/views/HomeView.vue"),
    meta: { title: "首页" },
  },
  {
    path: "/writing",
    name: "writing",
    component: () => import("@/views/WritingView.vue"),
    meta: { title: "日志" },
  },
  {
    path: "/work",
    name: "work",
    component: () => import("@/views/WorkView.vue"),
    meta: { title: "作品" },
  },
  {
    path: "/work/:slug",
    name: "work-detail",
    component: () => import("@/views/WorkDetailView.vue"),
    meta: { title: "作品详情" },
  },
  {
    path: "/writing/:slug",
    name: "writing-detail",
    component: () => import("@/views/WritingDetailView.vue"),
    meta: { title: "文章" },
  },
  {
    path: "/lab",
    name: "lab",
    component: () => import("@/views/LabView.vue"),
    meta: { title: "实验室" },
  },
  {
    path: "/contact",
    name: "contact",
    component: () => import("@/views/ContactView.vue"),
    meta: { title: "联系" },
  },
  {
    path: "/login",
    name: "login",
    component: () => import("@/views/LoginView.vue"),
    meta: { title: "登录", hideChrome: true },
  },
  {
    path: "/register",
    name: "register",
    component: () => import("@/views/RegisterView.vue"),
    meta: { title: "注册", hideChrome: true },
  },
  {
    path: "/admin",
    component: () => import("@/layouts/AdminLayout.vue"),
    meta: { requiresAuth: true, hideChrome: true },
    children: [
      {
        path: "",
        name: "admin-dashboard",
        component: () => import("@/views/admin/AdminDashboardView.vue"),
        meta: { title: "管理概览", adminLabel: "概览" },
      },
      {
        path: "posts",
        name: "admin-posts",
        component: () => import("@/views/admin/AdminPostsView.vue"),
        meta: { title: "管理 · 文章", adminLabel: "文章" },
      },
      {
        path: "posts/:id",
        name: "admin-post-edit",
        component: () => import("@/views/admin/AdminPostEditView.vue"),
        meta: { title: "管理 · 编辑文章", adminLabel: "编辑文章" },
      },
      {
        path: "projects",
        name: "admin-projects",
        component: () => import("@/views/admin/AdminProjectsView.vue"),
        meta: { title: "管理 · 项目", adminLabel: "项目" },
      },
      {
        path: "projects/:id",
        name: "admin-project-edit",
        component: () => import("@/views/admin/AdminProjectEditView.vue"),
        meta: { title: "管理 · 编辑项目", adminLabel: "编辑项目" },
      },
      {
        path: "about",
        name: "admin-about",
        component: () => import("@/views/admin/AdminAboutView.vue"),
        meta: { title: "管理 · 关于", adminLabel: "关于页" },
      },
      {
        path: "site",
        name: "admin-site",
        component: () => import("@/views/admin/AdminSiteSettingsView.vue"),
        meta: { title: "管理 · 站点设置", adminLabel: "站点设置" },
      },
      {
        path: "weather",
        name: "admin-weather",
        component: () => import("@/views/admin/AdminWeatherSettingsView.vue"),
        meta: { title: "管理 · 天气背景", adminLabel: "天气背景" },
      },
      {
        path: "messages",
        name: "admin-messages",
        component: () => import("@/views/admin/AdminMessagesView.vue"),
        meta: { title: "管理 · 留言", adminLabel: "留言" },
      },
      {
        path: "media",
        name: "admin-media",
        component: () => import("@/views/admin/AdminMediaView.vue"),
        meta: { title: "管理 · 媒体", adminLabel: "媒体库" },
      },
      {
        path: "users",
        name: "admin-users",
        component: () => import("@/views/admin/AdminUsersView.vue"),
        meta: { title: "管理 · 账号", adminLabel: "账号" },
      },
      {
        path: "api-logs",
        name: "admin-api-logs",
        component: () => import("@/views/admin/AdminApiLogsView.vue"),
        meta: { title: "管理 · API 日志", adminLabel: "API 日志" },
      },
    ],
  },
  {
    path: "/:pathMatch(.*)*",
    name: "not-found",
    component: () => import("@/views/NotFoundView.vue"),
  },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 };
  },
});

router.beforeEach((to) => {
  const auth = useAuthStore();

  if (to.meta.requiresAuth && !auth.isAuthenticated) {
    return { name: "login", query: { redirect: to.fullPath } };
  }

  if ((to.name === "login" || to.name === "register") && auth.isAuthenticated) {
    const redirect =
      typeof to.query.redirect === "string" ? to.query.redirect : "/admin";
    return redirect;
  }

  return true;
});

router.afterEach((to) => {
  const base = "你的名字";
  document.title = to.meta.title ? `${to.meta.title} · ${base}` : base;
});

export default router;
