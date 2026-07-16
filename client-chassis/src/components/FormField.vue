<script setup lang="ts">
defineProps<{
  id: string
  label: string
  modelValue: string
  type?: string
  placeholder?: string
  autocomplete?: string
  error?: string
}>()

defineEmits<{
  'update:modelValue': [value: string]
  blur: []
}>()
</script>

<template>
  <div class="field">
    <label class="field__label" :for="id">{{ label }}</label>
    <input
      :id="id"
      :type="type || 'text'"
      :value="modelValue"
      :placeholder="placeholder"
      :autocomplete="autocomplete"
      class="field__input"
      :class="{ 'field__input--error': error }"
      @input="$emit('update:modelValue', ($event.target as HTMLInputElement).value)"
      @blur="$emit('blur')"
    />
    <p v-if="error" class="field__error">{{ error }}</p>
  </div>
</template>

<style scoped>
/* ========== text-input — hairline border, 6px rounded ========== */

.field {
  display: flex;
  flex-direction: column;
  gap: var(--spacing-xxs);
}

.field__label {
  font: var(--text-label-sm);
  color: var(--color-body);
}

.field__input {
  height: 40px;
  padding: var(--spacing-xs) var(--spacing-sm);
  font: var(--text-body-md);
  color: var(--color-ink);
  background: var(--color-canvas-elevated);
  border: 1px solid var(--color-hairline);
  border-radius: var(--rounded-sm);
  transition: border-color 0.15s, box-shadow 0.15s;
}

.field__input::placeholder {
  color: var(--color-faint);
}

.field__input:focus {
  border-color: var(--color-ink);
  box-shadow: 0 0 0 1px var(--color-ink);
}

.field__input--error {
  border-color: var(--color-error);
}

.field__input--error:focus {
  border-color: var(--color-error);
  box-shadow: 0 0 0 1px var(--color-error);
}

.field__error {
  font: var(--text-body-sm);
  color: var(--color-error);
}
</style>
