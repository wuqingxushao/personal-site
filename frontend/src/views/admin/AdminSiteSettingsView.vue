<script setup>

import { ref, onMounted } from "vue";

import { storeToRefs } from "pinia";

import { useAuthStore } from "@/stores/auth";

import { adminGetSite, adminUpdateSite } from "@/api/admin";

import { useSiteContentStore } from "@/stores/siteContent";

import { applySiteTheme } from "@/utils/siteTheme";

import AdminPageHead from "@/components/admin/AdminPageHead.vue";

import AdminAlert from "@/components/admin/AdminAlert.vue";

import {

  DEFAULT_HOME,

  NAV_MODULE_DEFS,

  mergeHome,

  mergeNavModules,

} from "@/constants/siteDefaults";



const tabs = [

  { id: "basic", label: "基本信息" },

  { id: "home", label: "首页内容" },

  { id: "nav", label: "导航模块" },

  { id: "theme", label: "字体与颜色" },

];

const activeTab = ref("basic");



const auth = useAuthStore();

const { token } = storeToRefs(auth);

const siteStore = useSiteContentStore();



const form = ref({

  name: "",

  tagline: "",

  email: "",

  available: true,

  availableLabel: DEFAULT_HOME.availableLabel,

  social: [{ label: "", href: "" }],

  navModules: mergeNavModules(),

  home: mergeHome(),

  theme: {

    admin: { textColor: "#e8eaed", mutedColor: "#c4c8d0", fontSizeBase: "16px" },

    public: { textColor: "#e8eaed", mutedColor: "#c4c8d0", fontSizeBase: "16px" },

  },

});

const error = ref("");

const saved = ref(false);

const saving = ref(false);



function addSocial() {

  form.value = {

    ...form.value,

    social: [...form.value.social, { label: "", href: "" }],

  };

}



function removeSocial(index) {

  form.value = {

    ...form.value,

    social: form.value.social.filter((_, i) => i !== index),

  };

}



function moveNav(index, delta) {

  const list = [...form.value.navModules];

  const target = index + delta;

  if (target < 0 || target >= list.length) return;

  const tmp = list[index];

  list[index] = list[target];

  list[target] = tmp;

  form.value = {

    ...form.value,

    navModules: list.map((item, i) => ({ ...item, order: i })),

  };

}



function resetNavModules() {

  form.value = {

    ...form.value,

    navModules: mergeNavModules(),

  };

}



function resetHomeContent() {

  form.value = {

    ...form.value,

    home: mergeHome(),

  };

}



async function load() {

  error.value = "";

  try {

    const res = await adminGetSite(token.value);

    const data = res.data ?? {};

    form.value = {

      name: data.name ?? "",

      tagline: data.tagline ?? "",

      email: data.email ?? "",

      available: data.available !== false,

      availableLabel: data.home?.availableLabel ?? DEFAULT_HOME.availableLabel,

      social: (data.social?.length ? data.social : [{ label: "", href: "" }]).map((s) => ({

        label: s.label ?? "",

        href: s.href ?? "",

      })),

      navModules: mergeNavModules(data.navModules),

      home: mergeHome(data.home),

      theme: {

        admin: {

          textColor: data.theme?.admin?.textColor ?? "#e8eaed",

          mutedColor: data.theme?.admin?.mutedColor ?? "#c4c8d0",

          fontSizeBase: data.theme?.admin?.fontSizeBase ?? "16px",

        },

        public: {

          textColor: data.theme?.public?.textColor ?? "#e8eaed",

          mutedColor: data.theme?.public?.mutedColor ?? "#c4c8d0",

          fontSizeBase: data.theme?.public?.fontSizeBase ?? "16px",

        },

      },

    };

  } catch (e) {

    error.value = e?.message ?? "加载失败";

  }

}



async function save() {

  error.value = "";

  saved.value = false;

  saving.value = true;

  try {

    const social = form.value.social

      .map((s) => ({ label: s.label.trim(), href: s.href.trim() }))

      .filter((s) => s.label && s.href);

    const navModules = form.value.navModules.map((m, i) => ({

      id: m.id,

      label: m.label.trim() || NAV_MODULE_DEFS.find((d) => d.id === m.id)?.defaultLabel || m.id,

      path: m.path,

      routeName: m.routeName,

      enabled: Boolean(m.enabled),

      order: i,

    }));

    await adminUpdateSite(

      {

        name: form.value.name.trim(),

        tagline: form.value.tagline.trim(),

        email: form.value.email.trim(),

        available: form.value.available,

        social,

        navModules,

        home: {

          ...form.value.home,

          availableLabel: form.value.availableLabel.trim() || DEFAULT_HOME.availableLabel,

        },

        theme: form.value.theme,

      },

      token.value

    );

    siteStore.invalidateSite();

    await siteStore.loadSite();

    applySiteTheme("admin", form.value.theme);

    applySiteTheme("public", form.value.theme);

    saved.value = true;

  } catch (e) {

    error.value = e?.message ?? "保存失败";

  } finally {

    saving.value = false;

  }

}



onMounted(load);

</script>



<template>

  <div>

    <AdminPageHead

      title="站点设置"

      lead="配置站点名称、首页文案与模块、访客导航，以及主题颜色。双横线菜单里的「站点 ↗」会打开访客主站。"

    />



    <AdminAlert v-if="error">{{ error }}</AdminAlert>

    <AdminAlert v-if="saved" type="ok">已保存</AdminAlert>



    <div class="admin-tabs" role="tablist">

      <button

        v-for="tab in tabs"

        :key="tab.id"

        type="button"

        role="tab"

        class="admin-tab"

        :class="{ 'is-active': activeTab === tab.id }"

        @click="activeTab = tab.id"

      >

        {{ tab.label }}

      </button>

    </div>



    <form class="admin-panel admin-form" @submit.prevent="save">

      <div v-show="activeTab === 'basic'" class="admin-form-section">

        <h3 class="admin-form-section__title">基本信息</h3>

        <label>

          站点名称

          <input v-model="form.name" required placeholder="显示在首页大标题" />

        </label>

        <label>

          标语 / 副标题

          <input v-model="form.tagline" placeholder="首页标题下方一行简介" />

        </label>

        <label>

          联系邮箱

          <input v-model="form.email" type="email" placeholder="hello@example.com" />

        </label>

        <label class="admin-checkbox">

          <input v-model="form.available" type="checkbox" />

          显示合作状态

        </label>

        <label v-if="form.available">

          合作状态文案

          <input v-model="form.availableLabel" placeholder="如：可合作" />

        </label>



        <h3 class="admin-form-section__title">社交链接</h3>

        <p class="admin-form-hint">显示在首页页脚，可添加 GitHub、X 等外链。</p>

        <div v-for="(link, index) in form.social" :key="index" class="admin-inline-fields">

          <input v-model="link.label" placeholder="标签，如 GitHub" />

          <input v-model="link.href" type="url" placeholder="https://" />

          <button type="button" class="admin-btn" @click="removeSocial(index)">删除</button>

        </div>

        <button type="button" class="admin-btn" @click="addSocial">添加链接</button>

      </div>



      <div v-show="activeTab === 'home'" class="admin-form-section">

        <div class="admin-form-section__head">

          <h3 class="admin-form-section__title">首页 Hero</h3>

          <button type="button" class="admin-btn" @click="resetHomeContent">恢复默认文案</button>

        </div>

        <label>

          引导语（「你好，我是」）

          <input v-model="form.home.heroEyebrow" />

        </label>

        <label>

          引用金句

          <textarea v-model="form.home.heroQuote" rows="3" />

        </label>

        <label>

          底部座右铭

          <textarea v-model="form.home.heroMotto" rows="2" />

        </label>

        <div class="admin-theme-grid">

          <label>

            主按钮文案

            <input v-model="form.home.primaryCta.label" />

          </label>

          <label>

            主按钮链接

            <input v-model="form.home.primaryCta.path" placeholder="/work" />

          </label>

          <label>

            次按钮文案

            <input v-model="form.home.secondaryCta.label" />

          </label>

          <label>

            次按钮链接

            <input v-model="form.home.secondaryCta.path" placeholder="/writing" />

          </label>

        </div>



        <h3 class="admin-form-section__title">右侧卡片</h3>

        <div class="admin-theme-grid">

          <label>

            日志区标题

            <input v-model="form.home.recentLogs.title" />

          </label>

          <label>

            日志区链接文案

            <input v-model="form.home.recentLogs.linkLabel" />

          </label>

          <label>

            日志条数

            <input v-model.number="form.home.recentLogs.limit" type="number" min="1" max="12" />

          </label>

          <label>

            作品区标题

            <input v-model="form.home.featuredWorks.title" />

          </label>

          <label>

            作品区链接文案

            <input v-model="form.home.featuredWorks.linkLabel" />

          </label>

          <label>

            作品条数

            <input v-model.number="form.home.featuredWorks.limit" type="number" min="1" max="12" />

          </label>

        </div>

      </div>



      <div v-show="activeTab === 'nav'" class="admin-form-section">

        <div class="admin-form-section__head">

          <div>

            <h3 class="admin-form-section__title">导航模块</h3>

            <p class="admin-form-hint">

              固定五个模块，可改显示名称与是否在顶栏展示；路径与路由由系统绑定，无需填写 routeName。

            </p>

          </div>

          <button type="button" class="admin-btn" @click="resetNavModules">恢复默认</button>

        </div>

        <div

          v-for="(mod, index) in form.navModules"

          :key="mod.id"

          class="admin-nav-card"

        >

          <div class="admin-nav-card__meta">

            <span class="admin-nav-card__id">{{ mod.id }}</span>

            <span class="admin-nav-card__path">{{ mod.path }}</span>

          </div>

          <label class="admin-checkbox admin-nav-card__toggle">

            <input v-model="mod.enabled" type="checkbox" />

            在导航中显示

          </label>

          <input v-model="mod.label" placeholder="导航显示名称" />

          <div class="admin-nav-row__order">

            <button type="button" class="admin-btn" :disabled="index === 0" @click="moveNav(index, -1)">

              ↑

            </button>

            <button

              type="button"

              class="admin-btn"

              :disabled="index === form.navModules.length - 1"

              @click="moveNav(index, 1)"

            >

              ↓

            </button>

          </div>

        </div>

      </div>



      <div v-show="activeTab === 'theme'" class="admin-form-section">

        <h3 class="admin-form-section__title">管理端</h3>

        <div class="admin-theme-grid">

          <label>

            正文字色

            <input v-model="form.theme.admin.textColor" type="color" />

          </label>

          <label>

            次要文字色

            <input v-model="form.theme.admin.mutedColor" type="color" />

          </label>

          <label>

            基础字号

            <input v-model="form.theme.admin.fontSizeBase" placeholder="16px" />

          </label>

        </div>



        <h3 class="admin-form-section__title">访客端</h3>

        <div class="admin-theme-grid">

          <label>

            正文字色

            <input v-model="form.theme.public.textColor" type="color" />

          </label>

          <label>

            次要文字色

            <input v-model="form.theme.public.mutedColor" type="color" />

          </label>

          <label>

            基础字号

            <input v-model="form.theme.public.fontSizeBase" placeholder="16px" />

          </label>

        </div>

      </div>



      <div class="admin-form-footer">

        <button type="submit" class="admin-btn admin-btn--primary" :disabled="saving">

          {{ saving ? "保存中…" : "保存" }}

        </button>

      </div>

    </form>

  </div>

</template>



<style scoped>

.admin-inline-fields {

  display: grid;

  grid-template-columns: 1fr 2fr auto;

  gap: 0.5rem;

  margin-bottom: 0.5rem;

}

.admin-checkbox {

  display: flex;

  align-items: center;

  gap: 0.5rem;

}

.admin-tabs {

  display: flex;

  flex-wrap: wrap;

  gap: 0.5rem;

  margin-bottom: 1rem;

}

.admin-tab {

  padding: 0.45rem 0.85rem;

  border: 1px solid var(--glass-border);

  border-radius: 999px;

  background: var(--glass);

  color: inherit;

  font-size: 0.84rem;

  cursor: pointer;

}

.admin-tab.is-active {

  border-color: rgba(96, 165, 250, 0.55);

  background: rgba(96, 165, 250, 0.12);

}

.admin-form-section__head {

  display: flex;

  flex-wrap: wrap;

  align-items: flex-start;

  justify-content: space-between;

  gap: 0.75rem;

  margin-bottom: 0.75rem;

}

.admin-form-hint {

  margin: 0.25rem 0 0;

  font-size: 0.82rem;

  color: var(--admin-muted, var(--muted));

}

.admin-nav-card {

  display: grid;

  grid-template-columns: minmax(120px, 1fr) auto 1.5fr auto;

  gap: 0.65rem;

  align-items: center;

  padding: 0.75rem;

  margin-bottom: 0.5rem;

  border: 1px solid var(--glass-border);

  border-radius: 0.65rem;

  background: rgba(0, 0, 0, 0.15);

}

.admin-nav-card__meta {

  display: flex;

  flex-direction: column;

  gap: 0.15rem;

  font-size: 0.78rem;

  color: var(--admin-muted, var(--muted));

}

.admin-nav-card__id {

  font-family: var(--font-mono, monospace);

  color: rgba(96, 165, 250, 0.9);

}

.admin-nav-card__toggle {

  white-space: nowrap;

}

.admin-nav-row__order {

  display: flex;

  gap: 0.35rem;

}

.admin-theme-grid {

  display: grid;

  grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));

  gap: 0.75rem;

  margin-bottom: 1.25rem;

}

textarea {

  resize: vertical;

  min-height: 4rem;

}

@media (max-width: 720px) {

  .admin-nav-card {

    grid-template-columns: 1fr 1fr;

  }

}

</style>

