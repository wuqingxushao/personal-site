import { ref } from "vue";

export function useAuthFieldErrors(keys) {
  const empty = () => Object.fromEntries(keys.map((key) => [key, ""]));
  const fieldErrors = ref(empty());

  function clearField(key) {
    if (!fieldErrors.value[key]) return;
    fieldErrors.value = { ...fieldErrors.value, [key]: "" };
  }

  function clearAll() {
    fieldErrors.value = empty();
  }

  function hasErrors() {
    return Object.values(fieldErrors.value).some(Boolean);
  }

  return { fieldErrors, clearField, clearAll, hasErrors };
}
