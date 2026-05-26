<script setup>
import { site } from "@/data/mock";
</script>

<template>
  <footer class="site-footer">
    <div class="container">
      <span>© 2026 {{ site.name }}</span>
      <a :href="`mailto:${site.email}`">{{ site.email }}</a>
    </div>
  </footer>
</template>
