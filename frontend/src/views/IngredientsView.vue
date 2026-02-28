<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <h1 class="text-2xl font-bold text-slate-100">{{ t('ingredients.title') }}</h1>
      <button type="button" class="btn-primary" @click="openModal()">{{ t('ingredients.add') }}</button>
    </div>

    <div v-if="loading" class="flex justify-center py-12">
      <LoadingSpinner :label="t('common.loading')" size="lg" />
    </div>
    <div v-else-if="fetchError" class="card-enterprise p-4 text-red-400">
      {{ fetchError }}
    </div>
    <div v-else class="card-enterprise overflow-hidden">
      <table class="w-full">
        <thead class="bg-slate-800 text-left">
          <tr>
            <th class="px-6 py-4 text-slate-400 font-medium">{{ t('common.name') }}</th>
            <th class="px-6 py-4 text-slate-400 font-medium">{{ t('ingredients.stockQuantity') }}</th>
            <th class="px-6 py-4 text-slate-400 font-medium w-36">{{ t('common.actions') }}</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-slate-700">
          <tr v-for="item in ingredients" :key="item.id" class="hover:bg-slate-800/50">
            <td class="px-6 py-4 text-slate-100">{{ item.name }}</td>
            <td class="px-6 py-4 font-mono text-indigo-400">{{ formatQuantity(item.stockQuantity) }}</td>
            <td class="px-6 py-4">
              <button type="button" class="text-indigo-400 hover:underline mr-3" @click="openModal(item)">{{ t('common.edit') }}</button>
              <button type="button" class="text-red-400 hover:underline" @click="confirmDelete(item)">{{ t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-if="ingredients.length === 0" class="p-8 text-center text-slate-500">
        {{ t('ingredients.noItems') }}
      </div>
    </div>

    <!-- Modal -->
    <div v-if="showModal" class="fixed inset-0 bg-black/60 flex items-center justify-center z-20 p-4" @click.self="showModal = false">
      <div class="card-enterprise p-6 w-full max-w-md" @click.stop>
        <h2 class="text-lg font-semibold text-slate-100 mb-4">{{ editingId ? t('ingredients.editTitle') : t('ingredients.newTitle') }}</h2>
        <form @submit.prevent="submitForm">
          <div class="mb-4">
            <label class="block text-slate-400 text-sm mb-1">{{ t('common.name') }}</label>
            <input v-model="form.name" type="text" class="input-enterprise" :placeholder="t('ingredients.placeholderName')" required />
          </div>
          <div class="mb-6">
            <label class="block text-slate-400 text-sm mb-1">{{ t('ingredients.stockQuantity') }}</label>
            <input v-model.number="form.stockQuantity" type="number" step="any" min="0" class="input-enterprise" required />
          </div>
          <div class="flex justify-end gap-2">
            <button type="button" class="btn-secondary" @click="showModal = false">{{ t('common.cancel') }}</button>
            <button type="submit" class="btn-primary" :disabled="saving">{{ t('common.save') }}</button>
          </div>
        </form>
      </div>
    </div>

    <!-- Delete confirmation -->
    <div v-if="itemToDelete" class="fixed inset-0 bg-black/60 flex items-center justify-center z-20 p-4" @click.self="itemToDelete = null">
      <div class="card-enterprise p-6 w-full max-w-sm" @click.stop>
        <p class="text-slate-100 mb-4">{{ t('ingredients.deleteConfirm', { name: itemToDelete.name }) }}</p>
        <div class="flex justify-end gap-2">
          <button type="button" class="btn-secondary" @click="itemToDelete = null">{{ t('common.cancel') }}</button>
          <button type="button" class="px-4 py-2 bg-red-600 hover:bg-red-700 text-white rounded-lg" @click="performDelete">{{ t('common.delete') }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ingredientApi } from '../api/client'
import { useToast } from '../composables/useToast'
import LoadingSpinner from '../components/LoadingSpinner.vue'

const { t } = useI18n()
const { success, error: showError } = useToast()
const ingredients = ref([])
const loading = ref(true)
const saving = ref(false)
const fetchError = ref(null)
const showModal = ref(false)
const editingId = ref(null)
const itemToDelete = ref(null)
const form = ref({ name: '', stockQuantity: 0 })

function formatQuantity(value) {
  if (value == null) return '—'
  const n = Number(value)
  return Number.isInteger(n) ? n : n.toFixed(2)
}

async function loadIngredients() {
  loading.value = true
  fetchError.value = null
  try {
    const { data } = await ingredientApi.getAll()
    ingredients.value = data || []
  } catch (e) {
    fetchError.value = e.response?.data?.message || e.message || t('dashboard.failedToLoad')
    showError(fetchError.value)
  } finally {
    loading.value = false
  }
}

function openModal(item = null) {
  editingId.value = item?.id ?? null
  form.value = {
    name: item?.name ?? '',
    stockQuantity: item?.stockQuantity ?? 0,
  }
  showModal.value = true
}

async function submitForm() {
  saving.value = true
  try {
    if (editingId.value) {
      await ingredientApi.update(editingId.value, form.value)
      success(t('ingredients.updated'))
    } else {
      await ingredientApi.create(form.value)
      success(t('ingredients.created'))
    }
    showModal.value = false
    await loadIngredients()
  } catch (e) {
    const msg = e.response?.data?.message || e.message || t('ingredients.saveFailed')
    showError(msg)
  } finally {
    saving.value = false
  }
}

function confirmDelete(item) {
  itemToDelete.value = item
}

async function performDelete() {
  if (!itemToDelete.value) return
  try {
    await ingredientApi.delete(itemToDelete.value.id)
    success(t('ingredients.deleted'))
    itemToDelete.value = null
    await loadIngredients()
  } catch (e) {
    showError(e.response?.data?.message || e.message || t('ingredients.deleteFailed'))
  }
}

onMounted(loadIngredients)
</script>
