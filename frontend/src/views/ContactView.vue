<script setup>
import { ref } from "vue";
import { site } from "@/data/mock";

const form = ref({ name: "", email: "", subject: "", body: "", website: "" });
const status = ref("idle");
const copied = ref(false);

async function submit() {
  if (form.value.website) return;
  status.value = "sending";
  await new Promise((r) => setTimeout(r, 600));
  status.value = "ok";
  form.value = { name: "", email: "", subject: "", body: "", website: "" };
}

async function copyEmail() {
  await navigator.clipboard?.writeText(site.email);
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
        <button type="button" class="email-copy" @click="copyEmail">
          {{ site.email }}
          <span class="copy-hint">{{ copied ? "已复制" : "点击复制" }}</span>
        </button>
        <ul class="social-list">
          <li v-for="s in site.social" :key="s.label">
            <a :href="s.href" target="_blank" rel="noopener">{{ s.label }} ↗</a>
          </li>
        </ul>
      </div>
      <form class="contact-form content-glass panel" @submit.prevent="submit">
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
        <button type="submit" class="btn-explore" :disabled="status === 'sending'">
          {{ status === "sending" ? "发送中…" : status === "ok" ? "已发送（演示）" : "发送" }}
        </button>
        <p class="form-note">V1 前端演示，提交暂未接后端 API。</p>
      </form>
    </div>
  </div>
</template>
