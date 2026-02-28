<template>
  <div>
    <h1 class="text-2xl font-bold text-slate-100 mb-2">{{ t('dashboard.title') }}</h1>
    <p class="text-slate-400 mb-8">{{ t('dashboard.subtitle') }}</p>

    <div v-if="loading" class="flex justify-center py-12">
      <LoadingSpinner :label="t('common.loading')" size="lg" />
    </div>
    <div v-else-if="error" class="card-enterprise p-4 mb-6 text-red-400">
      {{ error }}
    </div>
    <template v-else>
      <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
        <div class="card-enterprise p-6">
          <p class="text-slate-400 text-sm font-medium">{{ t('dashboard.rawMaterials') }}</p>
          <p class="text-2xl font-bold text-slate-100 mt-1">{{ ingredients.length }}</p>
          <p class="text-slate-500 text-xs mt-1">{{ t('dashboard.totalItems') }}</p>
        </div>
        <div class="card-enterprise p-6">
          <p class="text-slate-400 text-sm font-medium">{{ t('dashboard.products') }}</p>
          <p class="text-2xl font-bold text-slate-100 mt-1">{{ products.length }}</p>
          <p class="text-slate-500 text-xs mt-1">{{ t('dashboard.catalogSize') }}</p>
        </div>
        <div class="card-enterprise p-6" :class="lowStockCount > 0 ? 'ring-2 ring-amber-500/50' : ''">
          <p class="text-slate-400 text-sm font-medium">{{ t('dashboard.lowStock') }}</p>
          <p class="text-2xl font-bold mt-1" :class="lowStockCount > 0 ? 'text-amber-400' : 'text-emerald-400'">
            {{ lowStockCount }}
          </p>
          <p class="text-slate-500 text-xs mt-1">{{ t('dashboard.itemsBelow', { n: lowStockThreshold }) }}</p>
        </div>
      </div>

      <div class="card-enterprise overflow-hidden">
        <div class="px-6 py-4 border-b border-slate-700">
          <h2 class="text-lg font-semibold text-slate-100">{{ t('dashboard.stockByRawMaterial') }}</h2>
        </div>
        <div v-if="ingredients.length === 0" class="p-8 text-center text-slate-500">
          {{ t('dashboard.noRawMaterials') }}
          <router-link to="/ingredients" class="text-indigo-400 hover:underline">{{ t('nav.rawMaterials') }}</router-link>.
        </div>
        <div v-else class="divide-y divide-slate-700">
          <div
            v-for="ingredient in ingredients"
            :key="ingredient.id"
            class="flex items-center justify-between px-6 py-4 hover:bg-slate-800/50"
            :class="isLowStock(ingredient) ? 'bg-amber-500/5' : ''"
          >
            <div class="flex items-center gap-3">
              <span class="font-medium text-slate-100">{{ ingredient.name }}</span>
              <span v-if="isLowStock(ingredient)" class="text-xs px-2 py-0.5 rounded bg-amber-500/20 text-amber-400">{{ t('dashboard.lowStockBadge') }}</span>
            </div>
            <span class="font-mono text-indigo-400">{{ formatQuantity(ingredient.stockQuantity) }}</span>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ingredientApi, productApi } from '../api/client'
import LoadingSpinner from '../components/LoadingSpinner.vue'

const { t } = useI18n()
const LOW_STOCK_THRESHOLD = 25

const ingredients = ref([])
const products = ref([])
const loading = ref(true)
const error = ref(null)
const lowStockThreshold = ref(LOW_STOCK_THRESHOLD)

const lowStockCount = computed(() =>
  ingredients.value.filter((i) => isLowStock(i)).length
)

function isLowStock(ingredient) {
  const qty = Number(ingredient.stockQuantity)
  return !Number.isNaN(qty) && qty < LOW_STOCK_THRESHOLD
}

function formatQuantity(value) {
  if (value == null) return '—'
  const n = Number(value)
  return Number.isInteger(n) ? n : n.toFixed(2)
}

async function loadData() {
  loading.value = true
  error.value = null
  try {
    const [ingRes, prodRes] = await Promise.all([
      ingredientApi.getAll(),
      productApi.getAll(),
    ])
    ingredients.value = ingRes.data || []
    products.value = prodRes.data || []
  } catch (e) {
    error.value = e.response?.data?.message || e.message || t('dashboard.failedToLoad')
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>
