<script setup>
defineProps({
  type: {
    type: String,
    default: "error",
    validator: (v) => ["error", "ok"].includes(v),
  },
});
</script>

<template>
  <p class="admin-alert" :class="type === 'ok' ? 'admin-alert--ok' : 'admin-alert--error'" role="alert">
    <slot />
  </p>
</template>
