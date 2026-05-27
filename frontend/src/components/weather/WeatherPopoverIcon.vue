<script setup>
defineProps({
  name: { type: String, required: true },
  size: { type: [Number, String], default: 16 },
});
</script>

<template>
  <svg
    class="weather-popover-icon"
    :width="size"
    :height="size"
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    stroke-width="1.75"
    stroke-linecap="round"
    stroke-linejoin="round"
    aria-hidden="true"
  >
    <template v-if="name === 'search'">
      <circle cx="11" cy="11" r="6.5" />
      <path d="M16 16L20 20" />
    </template>
    <template v-else-if="name === 'locate'">
      <circle cx="12" cy="12" r="3" />
      <path d="M12 2v2M12 20v2M2 12h2M20 12h2" />
    </template>
    <template v-else-if="name === 'pin'">
      <path d="M12 21s6-5.2 6-10a6 6 0 1 0-12 0c0 4.8 6 10 6 10z" />
      <circle cx="12" cy="11" r="2" />
    </template>
    <template v-else-if="name === 'rain'">
      <path d="M7 14a4 4 0 0 1 8 0" />
      <path d="M8 18v2M12 17v3M16 18v2" />
    </template>
    <template v-else-if="name === 'snow'">
      <path d="M7 14a4 4 0 0 1 8 0" />
      <path d="M8 18l1 2M12 17v3M16 18l-1 2M10 20h4" />
    </template>
    <template v-else-if="name === 'sun'">
      <circle cx="12" cy="12" r="3.5" />
      <path d="M12 2v2M12 20v2M2 12h2M20 12h2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4" />
    </template>
    <template v-else-if="name === 'fog'">
      <path d="M6 14h12M5 17h14M7 11h10" />
    </template>
    <template v-else-if="name === 'upload'">
      <path d="M12 16V6M8 10l4-4 4 4" />
      <path d="M5 20h14" />
    </template>
    <template v-else-if="name === 'trash'">
      <path d="M4 7h16M9 7V5h6v2M10 11v6M14 11v6M6 7l1 12h10l1-12" />
    </template>
    <template v-else-if="name === 'frame'">
      <rect x="4" y="6" width="16" height="12" rx="1.5" />
      <path d="M8 10h8M8 14h5" />
    </template>
    <template v-else-if="name === 'soft'">
      <path d="M12 20c-3.5 0-6-2.5-6-6 0-3 2-5 6-8 4 3 6 5 6 8 0 3.5-2.5 6-6 6z" />
    </template>
    <template v-else-if="name === 'chevron-down'">
      <path d="M6 9l6 6 6-6" />
    </template>
  </svg>
</template>
