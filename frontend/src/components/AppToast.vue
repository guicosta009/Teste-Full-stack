<template>
  <div class="fixed bottom-4 right-4 z-50 flex flex-col gap-2">
    <div
      v-for="t in toasts"
      :key="t.id"
      :class="[
        'px-4 py-3 rounded-lg shadow-lg text-sm font-medium text-white',
        t.type === 'success' && 'bg-emerald-500',
        t.type === 'error' && 'bg-red-500',
        t.type === 'info' && 'bg-indigo-500',
      ]"
    >
      {{ t.message }}
    </div>
  </div>
</template>

<script setup>
import { useToast } from '../composables/useToast'

const { toasts } = useToast()
</script>
