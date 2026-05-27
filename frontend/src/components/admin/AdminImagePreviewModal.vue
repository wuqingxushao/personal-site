<script setup>
import { watch, onUnmounted } from "vue";

const props = defineProps({
  open: { type: Boolean, default: false },
  src: { type: String, default: "" },
  title: { type: String, default: "" },
});

const emit = defineEmits(["close"]);

function onKeydown(event) {
  if (event.key === "Escape") {
    emit("close");
  }
}

watch(
  () => props.open,
  (isOpen) => {
    if (isOpen) {
      document.addEventListener("keydown", onKeydown);
      document.body.style.overflow = "hidden";
    } else {
      document.removeEventListener("keydown", onKeydown);
      document.body.style.overflow = "";
    }
  }
);

onUnmounted(() => {
  document.removeEventListener("keydown", onKeydown);
  document.body.style.overflow = "";
});
</script>

<template>
  <Teleport to="body">
    <div
      v-if="open && src"
      class="admin-lightbox"
      role="presentation"
      @click.self="emit('close')"
    >
      <div
        class="admin-lightbox__panel"
        role="dialog"
        aria-modal="true"
        :aria-label="title || '图片预览'"
      >
        <button type="button" class="admin-lightbox__close" aria-label="关闭" @click="emit('close')">
          ×
        </button>
        <div class="admin-lightbox__stage">
          <img :src="src" :alt="title" class="admin-lightbox__img" />
        </div>
        <p v-if="title" class="admin-lightbox__caption">{{ title }}</p>
      </div>
    </div>
  </Teleport>
</template>
