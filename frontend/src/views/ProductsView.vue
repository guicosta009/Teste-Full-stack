<template>
  <div>
    <div class="flex items-center justify-between mb-6">
      <h1 class="text-2xl font-bold text-slate-100">{{ t('products.title') }}</h1>
      <button type="button" class="btn-primary" @click="openModal()">{{ t('products.add') }}</button>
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
            <th class="px-6 py-4 text-slate-400 font-medium">{{ t('products.price') }}</th>
            <th class="px-6 py-4 text-slate-400 font-medium w-36">{{ t('common.actions') }}</th>
          </tr>
        </thead>
        <tbody class="divide-y divide-slate-700">
          <tr v-for="product in products" :key="product.id" class="hover:bg-slate-800/50">
            <td class="px-6 py-4 text-slate-100">{{ product.name }}</td>
            <td class="px-6 py-4 font-mono text-indigo-400">{{ formatPrice(product.price) }}</td>
            <td class="px-6 py-4">
              <button type="button" class="text-indigo-400 hover:underline mr-3" @click="openModal(product)">{{ t('common.edit') }}</button>
              <button type="button" class="text-red-400 hover:underline" @click="confirmDelete(product)">{{ t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-if="products.length === 0" class="p-8 text-center text-slate-500">
        {{ t('products.noItems') }}
      </div>
    </div>

    <!-- Product modal -->
    <div v-if="showModal" class="fixed inset-0 bg-black/60 flex items-center justify-center z-20 p-4 overflow-y-auto" @click.self="showModal = false">
      <div class="card-enterprise p-6 w-full max-w-lg my-8" @click.stop>
        <h2 class="text-lg font-semibold text-slate-100 mb-4">{{ editingId ? t('products.editTitle') : t('products.newTitle') }}</h2>
        <form @submit.prevent="submitProduct">
          <div class="mb-4">
            <label class="block text-slate-400 text-sm mb-1">{{ t('common.name') }}</label>
            <input v-model="form.name" type="text" class="input-enterprise" :placeholder="t('common.name')" required />
          </div>
          <div class="mb-4">
            <label class="block text-slate-400 text-sm mb-1">{{ t('products.priceSale') }}</label>
            <input v-model.number="form.price" type="number" step="0.01" min="0" class="input-enterprise" required />
          </div>
          <div class="mb-4">
            <div class="flex items-center justify-between mb-2">
              <label class="text-slate-400 text-sm">{{ t('products.components') }}</label>
              <button type="button" class="text-indigo-400 text-sm hover:underline" @click="addComposition">+ {{ t('common.add') }}</button>
            </div>
            <div v-for="(comp, index) in form.compositions" :key="index" class="flex gap-2 mb-2 items-center">
              <select v-model="comp.ingredientId" class="input-enterprise flex-1" required>
                <option value="">{{ t('products.selectIngredient') }}</option>
                <option v-for="ing in ingredients" :key="ing.id" :value="ing.id">{{ ing.name }}</option>
              </select>
              <input v-model.number="comp.requiredQuantity" type="number" step="any" min="0" placeholder="Qty" class="input-enterprise w-24" required />
              <button type="button" class="text-red-400 hover:underline px-2" @click="removeComposition(index)">×</button>
            </div>
          </div>
          <div class="flex justify-end gap-2">
            <button type="button" class="btn-secondary" @click="showModal = false">Cancel</button>
            <button type="submit" class="btn-primary" :disabled="saving">Save</button>
          </div>
        </form>
      </div>
    </div>

    <!-- Delete confirmation -->
    <div v-if="productToDelete" class="fixed inset-0 bg-black/60 flex items-center justify-center z-20 p-4" @click.self="productToDelete = null">
      <div class="card-enterprise p-6 w-full max-w-sm" @click.stop>
        <p class="text-slate-100 mb-4">{{ t('products.deleteConfirm', { name: productToDelete.name }) }}</p>
        <div class="flex justify-end gap-2">
          <button type="button" class="btn-secondary" @click="productToDelete = null">{{ t('common.cancel') }}</button>
          <button type="button" class="px-4 py-2 bg-red-600 hover:bg-red-700 text-white rounded-lg" @click="performDelete">{{ t('common.delete') }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { productApi, ingredientApi } from '../api/client'
import { useToast } from '../composables/useToast'
import LoadingSpinner from '../components/LoadingSpinner.vue'

const { t } = useI18n()
const { success, error: showError } = useToast()
const products = ref([])
const ingredients = ref([])
const loading = ref(true)
const saving = ref(false)
const fetchError = ref(null)
const showModal = ref(false)
const editingId = ref(null)
const productToDelete = ref(null)
const form = ref({
  name: '',
  price: 0,
  compositions: [],
})

function formatPrice(value) {
  if (value == null) return '—'
  return Number(value).toFixed(2)
}

function addComposition() {
  form.value.compositions.push({ ingredientId: '', ingredientName: '', requiredQuantity: 0 })
}

function removeComposition(index) {
  form.value.compositions.splice(index, 1)
}

async function loadProducts() {
  loading.value = true
  fetchError.value = null
  try {
    const { data } = await productApi.getAll()
    products.value = data || []
  } catch (e) {
    fetchError.value = e.response?.data?.message || e.message || t('dashboard.failedToLoad')
    showError(fetchError.value)
  } finally {
    loading.value = false
  }
}

async function loadIngredients() {
  try {
    const { data } = await ingredientApi.getAll()
    ingredients.value = data || []
  } catch (_) {
    ingredients.value = []
  }
}

function openModal(product = null) {
  editingId.value = product?.id ?? null
  form.value = {
    name: product?.name ?? '',
    price: product?.price ?? 0,
    compositions: (product?.compositions?.length ? product.compositions.map(c => ({
      ingredientId: c.ingredientId,
      ingredientName: c.ingredientName,
      requiredQuantity: c.requiredQuantity,
    })) : []),
  }
  if (form.value.compositions.length === 0) addComposition()
  showModal.value = true
}

async function submitProduct() {
  const payload = {
    name: form.value.name,
    price: form.value.price,
    compositions: form.value.compositions
      .filter(c => c.ingredientId && (c.requiredQuantity !== '' && c.requiredQuantity != null))
      .map(c => ({ ingredientId: Number(c.ingredientId), requiredQuantity: Number(c.requiredQuantity) })),
  }
  saving.value = true
  try {
    if (editingId.value) {
      await productApi.update(editingId.value, payload)
      success(t('products.updated'))
    } else {
      await productApi.create(payload)
      success(t('products.created'))
    }
    showModal.value = false
    await loadProducts()
  } catch (e) {
    showError(e.response?.data?.message || e.message || t('products.saveFailed'))
  } finally {
    saving.value = false
  }
}

function confirmDelete(product) {
  productToDelete.value = product
}

async function performDelete() {
  if (!productToDelete.value) return
  try {
    await productApi.delete(productToDelete.value.id)
    success(t('products.deleted'))
    productToDelete.value = null
    await loadProducts()
  } catch (e) {
    showError(e.response?.data?.message || e.message || t('products.deleteFailed'))
  }
}

onMounted(() => {
  loadProducts()
  loadIngredients()
})
</script>
