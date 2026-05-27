<script setup>

import { computed, onMounted, ref } from "vue";

import { storeToRefs } from "pinia";

import { useAuthStore } from "@/stores/auth";

import { adminGetApiLog, adminListApiLogs } from "@/api/admin";

import AdminPageHead from "@/components/admin/AdminPageHead.vue";

import AdminAlert from "@/components/admin/AdminAlert.vue";

import AdminApiLogDetailModal from "@/components/admin/AdminApiLogDetailModal.vue";



const auth = useAuthStore();

const { token } = storeToRefs(auth);



const logs = ref([]);

const meta = ref({ page: 1, size: 30, total: 0 });

const error = ref("");

const loading = ref(false);

const selected = ref(null);

const detailLoading = ref(false);



const detailOpen = computed(() => detailLoading.value || selected.value != null);



function formatTime(value) {

  if (!value) return "—";

  const d = new Date(value);

  if (Number.isNaN(d.getTime())) return value;

  return d.toLocaleString("zh-CN");

}



async function load(page = meta.value.page) {

  loading.value = true;

  error.value = "";

  try {

    const res = await adminListApiLogs({ page, size: meta.value.size }, token.value);

    logs.value = res.data ?? [];

    meta.value = res.meta ?? { page, size: meta.value.size, total: logs.value.length };

  } catch (e) {

    error.value = e?.message ?? "加载失败";

  } finally {

    loading.value = false;

  }

}



async function openDetail(id) {

  detailLoading.value = true;

  selected.value = null;

  error.value = "";

  try {

    const res = await adminGetApiLog(id, token.value);

    selected.value = res.data ?? null;

  } catch (e) {

    error.value = e?.message ?? "加载详情失败";

  } finally {

    detailLoading.value = false;

  }

}



function closeDetail() {

  selected.value = null;

  detailLoading.value = false;

}



onMounted(() => load(1));

</script>



<template>

  <div>

    <AdminPageHead

      title="API 请求日志"

      lead="记录所有 API 的请求与响应内容（上传文件仅保留摘要），便于排查问题。"

    />



    <AdminAlert v-if="error">{{ error }}</AdminAlert>



    <div class="admin-panel admin-api-logs">
      <div class="admin-panel-inset admin-panel-inset--toolbar admin-api-logs__toolbar">

        <span class="admin-muted">共 {{ meta.total ?? 0 }} 条</span>

        <button type="button" class="admin-btn" :disabled="loading" @click="load(meta.page)">

          刷新

        </button>

      </div>



      <div v-if="loading" class="admin-panel-inset admin-panel-inset--loading admin-muted">加载中…</div>



      <div v-else class="admin-table-wrap">

        <table class="admin-table admin-api-logs__table">

          <thead>

            <tr>

              <th>时间</th>

              <th>方法</th>

              <th>路径</th>

              <th>状态</th>

              <th>耗时</th>

              <th>用户</th>

              <th />

            </tr>

          </thead>

          <tbody>

            <tr v-for="row in logs" :key="row.id">

              <td>{{ formatTime(row.createdAt) }}</td>

              <td><code>{{ row.method }}</code></td>

              <td class="admin-api-logs__uri">{{ row.uri }}</td>

              <td>{{ row.responseStatus }}</td>

              <td>{{ row.durationMs }}ms</td>

              <td>{{ row.username || "—" }}</td>

              <td>

                <button type="button" class="admin-btn admin-btn--sm" @click="openDetail(row.id)">

                  详情

                </button>

              </td>

            </tr>

          </tbody>

        </table>

      </div>



      <div
        v-if="meta.total > meta.size"
        class="admin-panel-inset admin-panel-inset--footer admin-api-logs__pager"
      >

        <button

          type="button"

          class="admin-btn"

          :disabled="meta.page <= 1 || loading"

          @click="load(meta.page - 1)"

        >

          上一页

        </button>

        <span class="admin-muted">第 {{ meta.page }} 页</span>

        <button

          type="button"

          class="admin-btn"

          :disabled="meta.page * meta.size >= meta.total || loading"

          @click="load(meta.page + 1)"

        >

          下一页

        </button>

      </div>

    </div>



    <AdminApiLogDetailModal

      :open="detailOpen"

      :loading="detailLoading"

      :log="selected"

      @close="closeDetail"

    />

  </div>

</template>



<style scoped>

.admin-api-logs__toolbar {

  display: flex;

  align-items: center;

  justify-content: space-between;

  margin-bottom: 0.75rem;

}



.admin-api-logs__table code {

  font-size: 0.78rem;

}



.admin-api-logs__uri {

  max-width: 18rem;

  overflow: hidden;

  text-overflow: ellipsis;

  white-space: nowrap;

}



.admin-api-logs__pager {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}



.admin-btn--sm {

  padding: 0.25rem 0.55rem;

  font-size: 0.78rem;

}

</style>

