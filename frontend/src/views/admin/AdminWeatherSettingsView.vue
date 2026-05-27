<script setup>
import { computed, onMounted, ref } from "vue";
import { storeToRefs } from "pinia";
import { useAuthStore } from "@/stores/auth";
import { useWeatherStore } from "@/stores/weather";
import {
  adminGetWeatherPreferences,
  adminUpdateWeatherPreferences,
  adminUploadMedia,
  adminSetWeatherCustomBackground,
  adminClearWeatherCustomBackground,
  adminSetWeatherPresetBackground,
  adminClearWeatherPresetBackground,
} from "@/api/admin";
import {
  WEATHERS,
  WEATHER_BACKGROUND_PRESETS,
  UPLOADED_BACKGROUND_ID,
  isUploadedBackgroundId,
} from "@/data/weatherBackgrounds";
import { mediaUrl } from "@/utils/mediaUrl";
import { resolveAuthToken } from "@/utils/authToken";
import AdminPageHead from "@/components/admin/AdminPageHead.vue";
import AdminAlert from "@/components/admin/AdminAlert.vue";

const LABELS = { rain: "雨", snow: "雪", clear: "晴", fog: "雾" };

const auth = useAuthStore();
const { token } = storeToRefs(auth);
const weatherStore = useWeatherStore();

const prefs = ref(null);
const error = ref("");
const saved = ref(false);
const saving = ref(false);
const uploading = ref(null);
const activeTab = ref("rain");

const backgroundIds = computed(() => prefs.value?.backgroundIds ?? {});
const customBackgrounds = computed(() => prefs.value?.customBackgrounds ?? {});
const presetBackgrounds = computed(() => prefs.value?.presetBackgrounds ?? {});

function cacheBust(url, mediaId) {
  if (!url) return "";
  if (!mediaId) return url;
  const sep = url.includes("?") ? "&" : "?";
  return `${url}${sep}v=${mediaId}`;
}

function presetOverrideUrl(weather, presetId) {
  const row = presetBackgrounds.value[weather]?.[presetId];
  if (!row?.url) return "";
  return cacheBust(mediaUrl(row.url), row.mediaId);
}

function presetThumb(weather, bg) {
  return presetOverrideUrl(weather, bg.id) || bg.webp || bg.png;
}

function customUrl(weather) {
  const row = customBackgrounds.value[weather];
  if (!row?.url) return "";
  return cacheBust(mediaUrl(row.url), row.mediaId);
}

function activePresetId(weather) {
  const id = backgroundIds.value[weather] ?? "uhd-full";
  if (isUploadedBackgroundId(id)) return null;
  return id;
}

function isUsingUploaded(weather) {
  const id = backgroundIds.value[weather];
  return isUploadedBackgroundId(id) && Boolean(customUrl(weather));
}

function currentSourceLabel(weather) {
  if (isUsingUploaded(weather)) return "已上传";
  const presetId = activePresetId(weather);
  const preset = WEATHER_BACKGROUND_PRESETS[weather]?.find((b) => b.id === presetId);
  const suffix = presetOverrideUrl(weather, presetId) ? "（已替换图）" : "";
  return `${preset?.label ?? "5K全幅"}${suffix}`;
}

function uploadKey(weather, presetId = null) {
  return presetId ? `${weather}:${presetId}` : weather;
}

function isUploading(weather, presetId = null) {
  return uploading.value === uploadKey(weather, presetId);
}

function syncLiveSite(data) {
  const payload = data ?? prefs.value;
  if (payload) {
    weatherStore.syncSitePreferences(payload);
  }
}

async function load() {
  error.value = "";
  try {
    const res = await adminGetWeatherPreferences(token.value);
    prefs.value = res.data ?? null;
    syncLiveSite(prefs.value);
  } catch (e) {
    error.value = e?.message ?? "加载失败";
  }
}

async function selectBackground(weather, id) {
  if (id === UPLOADED_BACKGROUND_ID && !customUrl(weather)) return;
  error.value = "";
  saved.value = false;
  saving.value = true;
  try {
    const storedId = id === UPLOADED_BACKGROUND_ID ? "custom" : id;
    const next = { ...backgroundIds.value, [weather]: storedId };
    const res = await adminUpdateWeatherPreferences({ backgroundIds: next }, token.value);
    prefs.value = res.data;
    syncLiveSite(res.data);
    saved.value = true;
  } catch (e) {
    error.value = e?.message ?? "保存失败";
  } finally {
    saving.value = false;
  }
}

async function onUploadCustom(weather, event) {
  const file = event.target.files?.[0];
  event.target.value = "";
  if (!file) return;
  error.value = "";
  uploading.value = uploadKey(weather);
  try {
    const authToken = resolveAuthToken(token.value);
    const uploaded = await adminUploadMedia(file, authToken, `weather-${weather}`);
    const mediaId = uploaded?.data?.id;
    if (!mediaId) throw new Error("上传未返回媒体 ID");
    const res = await adminSetWeatherCustomBackground(weather, mediaId, authToken);
    prefs.value = res.data;
    syncLiveSite(res.data);
    await selectBackground(weather, UPLOADED_BACKGROUND_ID);
  } catch (e) {
    error.value = e?.message ?? "上传失败";
  } finally {
    uploading.value = null;
  }
}

async function onUploadPreset(weather, presetId, event) {
  const file = event.target.files?.[0];
  event.target.value = "";
  if (!file) return;
  error.value = "";
  uploading.value = uploadKey(weather, presetId);
  try {
    const authToken = resolveAuthToken(token.value);
    const uploaded = await adminUploadMedia(
      file,
      authToken,
      `weather-${weather}-${presetId}`
    );
    const mediaId = uploaded?.data?.id;
    if (!mediaId) throw new Error("上传未返回媒体 ID");
    const res = await adminSetWeatherPresetBackground(weather, presetId, mediaId, authToken);
    prefs.value = res.data;
    syncLiveSite(res.data);
    await selectBackground(weather, presetId);
  } catch (e) {
    error.value = e?.message ?? "上传失败";
  } finally {
    uploading.value = null;
  }
}

async function clearPresetOverride(weather, presetId) {
  error.value = "";
  uploading.value = uploadKey(weather, presetId);
  try {
    const res = await adminClearWeatherPresetBackground(weather, presetId, token.value);
    prefs.value = res.data;
    syncLiveSite(res.data);
    saved.value = true;
  } catch (e) {
    error.value = e?.message ?? "恢复失败";
  } finally {
    uploading.value = null;
  }
}

async function removeCustom(weather) {
  error.value = "";
  uploading.value = uploadKey(weather);
  const wasUploaded = isUsingUploaded(weather);
  try {
    const res = await adminClearWeatherCustomBackground(weather, token.value);
    prefs.value = res.data;
    syncLiveSite(res.data);
    if (wasUploaded) {
      const fallback = WEATHER_BACKGROUND_PRESETS[weather]?.[0]?.id ?? "uhd-full";
      await selectBackground(weather, fallback);
    } else {
      saved.value = true;
    }
  } catch (e) {
    error.value = e?.message ?? "移除失败";
  } finally {
    uploading.value = null;
  }
}

onMounted(load);
</script>

<template>
  <div>
    <AdminPageHead
      title="天气背景"
      lead="每种天气有两种内置默认，可替换图片后点「应用」生效；上传自定义图会自动应用。全站背景会立即更新。"
    />

    <AdminAlert v-if="error">{{ error }}</AdminAlert>
    <AdminAlert v-if="saved" type="ok">已保存</AdminAlert>

    <div v-if="!prefs" class="admin-panel admin-panel-inset admin-muted">加载中…</div>

    <div v-else class="admin-weather-page">
      <nav class="admin-weather-tabs" role="tablist" aria-label="天气类型">
        <button
          v-for="w in WEATHERS"
          :key="w"
          type="button"
          role="tab"
          class="admin-weather-tabs__btn"
          :class="{ 'is-active': activeTab === w }"
          :aria-selected="activeTab === w"
          @click="activeTab = w"
        >
          {{ LABELS[w] }}天
        </button>
      </nav>

      <section
        v-for="w in WEATHERS"
        v-show="activeTab === w"
        :key="w"
        class="admin-panel admin-panel--padded admin-weather-card"
        role="tabpanel"
        :aria-label="`${LABELS[w]}天背景`"
      >
        <header class="admin-weather-card__head">
          <div>
            <h3 class="admin-weather-card__title">{{ LABELS[w] }}天背景</h3>
            <p class="admin-weather-card__current">
              当前使用：<strong>{{ currentSourceLabel(w) }}</strong>
            </p>
          </div>
        </header>

        <div class="admin-weather-block">
          <h4 class="admin-weather-block__title">内置预设</h4>
          <p class="admin-weather-block__hint">替换图片后点「应用」；上传后会自动应用该预设。</p>
          <div class="admin-weather-presets">
            <article
              v-for="bg in WEATHER_BACKGROUND_PRESETS[w]"
              :key="bg.id"
              class="admin-weather-preset-wrap"
            >
              <div
                class="admin-weather-preset"
                :class="{ 'is-active': activePresetId(w) === bg.id }"
              >
                <img :src="presetThumb(w, bg)" :alt="bg.label" loading="lazy" />
                <span
                  v-if="activePresetId(w) === bg.id"
                  class="admin-weather-preset__badge admin-weather-preset__badge--applied"
                >
                  已应用
                </span>
                <span
                  v-else-if="presetOverrideUrl(w, bg.id)"
                  class="admin-weather-preset__badge"
                >
                  已替换
                </span>
                <div class="admin-weather-preset__meta">
                  <span class="admin-weather-preset__label">{{ bg.label }}</span>
                  <span class="admin-weather-preset__hint">{{ bg.hint }}</span>
                </div>
              </div>
              <div class="admin-weather-preset__actions">
                <button
                  type="button"
                  class="admin-btn admin-btn--sm admin-btn--primary"
                  :disabled="saving || activePresetId(w) === bg.id"
                  @click="selectBackground(w, bg.id)"
                >
                  {{ saving ? "保存中…" : "应用" }}
                </button>
                <label class="admin-btn admin-btn--sm">
                  {{ isUploading(w, bg.id) ? "上传中…" : "替换" }}
                  <input
                    type="file"
                    accept="image/*"
                    class="admin-weather-file"
                    :disabled="isUploading(w, bg.id)"
                    @change="onUploadPreset(w, bg.id, $event)"
                  />
                </label>
                <button
                  v-if="presetOverrideUrl(w, bg.id)"
                  type="button"
                  class="admin-btn admin-btn--sm"
                  :disabled="isUploading(w, bg.id)"
                  @click="clearPresetOverride(w, bg.id)"
                >
                  恢复
                </button>
              </div>
            </article>
          </div>
        </div>

        <div class="admin-weather-block admin-weather-block--custom">
          <h4 class="admin-weather-block__title">独立上传</h4>
          <p class="admin-weather-block__hint">
            与两个内置预设并列的第三张背景；上传后自动应用，也可手动点「应用」。
          </p>
          <div class="admin-weather-custom">
            <div v-if="customUrl(w)" class="admin-weather-custom__row">
              <div
                class="admin-weather-preset admin-weather-preset--compact"
                :class="{ 'is-active': isUsingUploaded(w) }"
              >
                <img :src="customUrl(w)" :alt="`${LABELS[w]}已上传背景`" loading="lazy" />
                <span
                  v-if="isUsingUploaded(w)"
                  class="admin-weather-preset__badge admin-weather-preset__badge--applied"
                >
                  已应用
                </span>
              </div>
              <div class="admin-weather-custom__side">
                <button
                  type="button"
                  class="admin-btn admin-btn--sm admin-btn--primary"
                  :disabled="saving || isUsingUploaded(w) || !customUrl(w)"
                  @click="selectBackground(w, UPLOADED_BACKGROUND_ID)"
                >
                  {{ saving ? "保存中…" : "应用" }}
                </button>
                <label class="admin-btn admin-btn--sm">
                  {{ isUploading(w) ? "上传中…" : "替换" }}
                  <input
                    type="file"
                    accept="image/*"
                    class="admin-weather-file"
                    :disabled="isUploading(w)"
                    @change="onUploadCustom(w, $event)"
                  />
                </label>
                <button
                  type="button"
                  class="admin-btn admin-btn--sm"
                  :disabled="isUploading(w)"
                  @click="removeCustom(w)"
                >
                  删除
                </button>
              </div>
            </div>
            <div v-else class="admin-weather-custom__empty">
              <p class="admin-muted">尚未上传独立背景。</p>
              <label class="admin-btn admin-btn--sm">
                {{ isUploading(w) ? "上传中…" : "上传图片" }}
                <input
                  type="file"
                  accept="image/*"
                  class="admin-weather-file"
                  :disabled="isUploading(w)"
                  @change="onUploadCustom(w, $event)"
                />
              </label>
            </div>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.admin-weather-page {
  display: grid;
  gap: 0.85rem;
  max-width: 52rem;
}

.admin-weather-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 0.4rem;
  padding: 0.35rem;
  border-radius: 999px;
  border: 1px solid var(--glass-border);
  background: rgba(255, 255, 255, 0.04);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.06);
}

.admin-weather-tabs__btn {
  appearance: none;
  flex: 1 1 auto;
  min-width: 4.5rem;
  padding: 0.45rem 0.85rem;
  border: none;
  border-radius: 999px;
  font-size: 0.82rem;
  font-weight: 500;
  color: var(--admin-muted, var(--muted));
  background: transparent;
  cursor: pointer;
  transition:
    color 0.2s var(--ease),
    background 0.2s var(--ease),
    box-shadow 0.2s var(--ease);
}

.admin-weather-tabs__btn.is-active {
  color: var(--text);
  background: rgba(96, 165, 250, 0.22);
  box-shadow:
    inset 0 0 0 1px rgba(96, 165, 250, 0.45),
    0 4px 14px rgba(0, 0, 0, 0.2);
}

.admin-weather-card__head {
  margin-bottom: 1rem;
  padding-bottom: 0.85rem;
  border-bottom: 1px solid var(--glass-border);
}

.admin-weather-card__title {
  margin: 0 0 0.35rem;
  font-size: 1.05rem;
  font-weight: 500;
}

.admin-weather-card__current {
  margin: 0;
  font-size: 0.84rem;
  color: var(--admin-muted, var(--muted));
}

.admin-weather-block + .admin-weather-block {
  margin-top: 1.15rem;
  padding-top: 1.15rem;
  border-top: 1px solid var(--glass-border);
}

.admin-weather-block__title {
  margin: 0 0 0.25rem;
  font-size: 0.78rem;
  font-weight: 500;
  letter-spacing: 0.06em;
  text-transform: uppercase;
  color: var(--muted);
}

.admin-weather-block__hint {
  margin: 0 0 0.75rem;
  font-size: 0.8rem;
  color: var(--admin-muted, var(--muted));
  line-height: 1.5;
}

.admin-weather-presets {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0.85rem;
}

@media (max-width: 560px) {
  .admin-weather-presets {
    grid-template-columns: 1fr;
  }
}

.admin-weather-preset-wrap {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.admin-weather-preset {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: 0.35rem;
  padding: 0.5rem;
  border: 1px solid var(--glass-border);
  border-radius: 0.75rem;
  background: rgba(255, 255, 255, 0.04);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.05);
  color: inherit;
  text-align: left;
  transition:
    border-color 0.2s var(--ease),
    box-shadow 0.2s var(--ease);
  width: 100%;
}

.admin-weather-preset.is-active {
  border-color: rgba(96, 165, 250, 0.55);
  box-shadow:
    0 0 0 1px rgba(96, 165, 250, 0.35),
    inset 0 1px 0 rgba(255, 255, 255, 0.08);
}

.admin-weather-preset--compact {
  flex: 0 0 min(200px, 42%);
  max-width: 220px;
}

.admin-weather-preset img {
  width: 100%;
  aspect-ratio: 16 / 10;
  object-fit: cover;
  border-radius: 0.45rem;
}

.admin-weather-preset__meta {
  display: grid;
  gap: 0.15rem;
}

.admin-weather-preset__badge {
  position: absolute;
  top: 0.65rem;
  right: 0.65rem;
  padding: 0.12rem 0.4rem;
  border-radius: 999px;
  background: rgba(96, 165, 250, 0.85);
  color: #0b1220;
  font-size: 0.65rem;
  font-weight: 600;
}

.admin-weather-preset__badge--applied {
  background: rgba(52, 211, 153, 0.9);
}

.admin-weather-preset__label {
  font-size: 0.82rem;
  font-weight: 500;
}

.admin-weather-preset__hint {
  font-size: 0.72rem;
  color: var(--admin-muted, var(--muted));
}

.admin-weather-preset__actions {
  display: flex;
  flex-wrap: wrap;
  gap: 0.35rem;
}

.admin-weather-custom__row {
  display: flex;
  flex-wrap: wrap;
  align-items: flex-start;
  gap: 0.85rem;
}

.admin-weather-custom__side {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 0.35rem;
  padding-top: 0.15rem;
}

.admin-weather-custom__empty {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 0.65rem;
  padding: 0.85rem 1rem;
  border-radius: 0.65rem;
  border: 1px dashed var(--glass-border);
  background: rgba(255, 255, 255, 0.03);
}

.admin-weather-custom__empty p {
  margin: 0;
}

.admin-weather-file {
  display: none;
}

.admin-btn--primary {
  border-color: rgba(96, 165, 250, 0.55);
  background: rgba(96, 165, 250, 0.22);
}
</style>
