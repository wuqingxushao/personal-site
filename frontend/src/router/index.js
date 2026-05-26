import { createRouter, createWebHistory } from "vue-router";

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

router.afterEach((to) => {
  const base = "你的名字";
  document.title = to.meta.title ? `${to.meta.title} · ${base}` : base;
});

export default router;
