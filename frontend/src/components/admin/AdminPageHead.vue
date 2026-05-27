<script setup>
defineProps({
  title: { type: String, required: true },
  lead: { type: String, default: "" },
});
</script>

<template>
  <header class="admin-page-head">
    <div class="admin-page-head__text">
      <h1>{{ title }}</h1>
      <p v-if="lead" class="admin-page-head__lead">{{ lead }}</p>
    </div>
    <div v-if="$slots.actions" class="admin-page-head__actions">
      <slot name="actions" />
    </div>
  </header>
</template>
