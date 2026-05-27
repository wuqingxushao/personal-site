<script setup>
import { ref, onMounted } from "vue";
import { storeToRefs } from "pinia";
import { useAuthStore } from "@/stores/auth";
import { adminListProjects, adminDeleteProject } from "@/api/admin";
import AdminPageHead from "@/components/admin/AdminPageHead.vue";
import AdminAlert from "@/components/admin/AdminAlert.vue";
import AdminEmpty from "@/components/admin/AdminEmpty.vue";

const auth = useAuthStore();
const { token } = storeToRefs(auth);

const projects = ref([]);
const loading = ref(true);
const error = ref("");

async function load() {
  loading.value = true;
  error.value = "";
  try {
    const res = await adminListProjects(token.value);
    projects.value = res.data ?? [];
  } catch (e) {
    error.value = e?.message ?? "加载失败";
  } finally {
    loading.value = false;
  }
}

async function remove(id) {
  if (!confirm("确定删除这个项目？")) return;
  try {
    await adminDeleteProject(id, token.value);
    projects.value = projects.value.filter((p) => p.id !== id);
  } catch (e) {
    error.value = e?.message ?? "删除失败";
  }
}

onMounted(load);
</script>

<template>
  <div>
    <AdminPageHead title="项目" lead="作品与实验室条目，支持 work / lab 类型。">
      <template #actions>
        <RouterLink class="admin-btn admin-btn--primary" to="/admin/projects/new">新建</RouterLink>
      </template>
    </AdminPageHead>

    <AdminAlert v-if="error">{{ error }}</AdminAlert>

    <div class="admin-panel">
      <AdminEmpty v-if="loading">加载中…</AdminEmpty>
      <AdminEmpty v-else-if="!projects.length">暂无项目。</AdminEmpty>
      <table v-else class="admin-table">
        <thead>
          <tr>
            <th>标题</th>
            <th class="col-type">类型</th>
            <th class="col-slug">Slug</th>
            <th>状态</th>
            <th />
          </tr>
        </thead>
        <tbody>
          <tr v-for="project in projects" :key="project.id">
            <td>
              <div class="admin-table__title">{{ project.title }}</div>
            </td>
            <td class="col-type">{{ project.type }}</td>
            <td class="col-slug">
              <span class="admin-table__meta">{{ project.slug }}</span>
            </td>
            <td>
              <span
                class="admin-badge"
                :class="project.status === 'published' ? 'admin-badge--published' : 'admin-badge--draft'"
              >
                {{ project.status === "published" ? "已发布" : "草稿" }}
              </span>
            </td>
            <td>
              <div class="admin-actions-inline">
                <RouterLink class="admin-btn admin-btn--sm" :to="`/admin/projects/${project.id}`">
                  编辑
                </RouterLink>
                <button type="button" class="admin-btn admin-btn--sm admin-btn--danger" @click="remove(project.id)">
                  删除
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>
