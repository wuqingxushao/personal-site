<script setup>
import { onMounted } from "vue";
import { useRouter } from "vue-router";
import { storeToRefs } from "pinia";
import { useSiteContentStore } from "@/stores/siteContent";
import { useAuthStore } from "@/stores/auth";

const siteStore = useSiteContentStore();
const auth = useAuthStore();
const router = useRouter();
const { isAuthenticated } = storeToRefs(auth);

onMounted(() => {
  siteStore.loadSite();
});

function logout() {
  auth.logout();
  router.push("/");
}
</script>

<template>
  <footer class="site-footer">
    <div class="container">
      <span>© 2026 {{ siteStore.site?.name ?? "…" }}</span>
      <a v-if="siteStore.site?.email" :href="`mailto:${siteStore.site.email}`">
        {{ siteStore.site.email }}
      </a>
    </div>
  </footer>
</template>
