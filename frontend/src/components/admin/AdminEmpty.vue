<script setup>
defineProps({
  compact: { type: Boolean, default: false },
});
</script>

<template>
  <p class="admin-empty" :class="{ 'admin-empty--compact': compact }">
    <slot />
  </p>
</template>
