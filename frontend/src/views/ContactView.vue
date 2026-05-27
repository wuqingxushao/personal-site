<script setup>
import { ref, onMounted } from "vue";
import { useSiteContentStore } from "@/stores/siteContent";
import { submitContact } from "@/api/public";

const siteStore = useSiteContentStore();

const form = ref({ name: "", email: "", subject: "", body: "", website: "" });
const status = ref("idle");
const error = ref("");
const copied = ref(false);

onMounted(() => {
  siteStore.loadSite();
});

async function submit() {
  if (form.value.website) return;
  status.value = "sending";
  error.value = "";
  try {
    await submitContact({
      name: form.value.name.trim(),
      email: form.value.email.trim(),
      subject: form.value.subject.trim(),
      body: form.value.body.trim(),
    });
    status.value = "ok";
    form.value = { name: "", email: "", subject: "", body: "", website: "" };
  } catch (e) {
    status.value = "idle";
    error.value = e?.message ?? "发送失败";
  }
}

async function copyEmail() {
  const email = siteStore.site?.email;
  if (!email) return;
  await navigator.clipboard?.writeText(email);
  copied.value = true;
  setTimeout(() => (copied.value = false), 2000);
}
</script>

<template>
  <div class="page-inner">
    <div class="container contact-layout">
      <div class="contact-aside content-glass panel">
        <h1 class="page-title">联系</h1>
        <p class="page-lead">合作、咨询或打个招呼。</p>
        <button
          v-if="siteStore.site"
          type="button"
          class="email-copy"
          @click="copyEmail"
        >
          {{ siteStore.site.email }}
          <span class="copy-hint">{{ copied ? "已复制" : "点击复制" }}</span>
        </button>
        <ul v-if="siteStore.site" class="social-list">
          <li v-for="s in siteStore.site.social" :key="s.label">
            <a :href="s.href" target="_blank" rel="noopener">{{ s.label }} ↗</a>
          </li>
        </ul>
      </div>
      <form class="contact-form content-glass panel" novalidate @submit.prevent="submit">
        <input
          v-model="form.website"
          type="text"
          name="website"
          class="honeypot"
          tabindex="-1"
          autocomplete="off"
          aria-hidden="true"
        />
        <label>
          <span>姓名</span>
          <input v-model="form.name" type="text" required autocomplete="name" />
        </label>
        <label>
          <span>邮箱</span>
          <input v-model="form.email" type="email" required autocomplete="email" />
        </label>
        <label>
          <span>主题</span>
          <input v-model="form.subject" type="text" required />
        </label>
        <label>
          <span>留言</span>
          <textarea v-model="form.body" rows="5" required />
        </label>
        <p v-if="error" class="form-note" style="color: #fca5a5">{{ error }}</p>
        <button type="submit" class="btn-explore" :disabled="status === 'sending'">
          {{ status === "sending" ? "发送中…" : status === "ok" ? "已发送" : "发送" }}
        </button>
      </form>
    </div>
  </div>
</template>
