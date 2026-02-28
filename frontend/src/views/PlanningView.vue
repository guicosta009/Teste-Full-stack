<template>
  <div>
    <h1 class="text-2xl font-bold text-slate-100 mb-2">{{ t('planning.title') }}</h1>
    <p class="text-slate-400 mb-8">{{ t('planning.subtitle') }}</p>

    <!-- Produção desejada: escolher produto e quantidade -->
    <div class="card-enterprise p-6 mb-8">
      <h2 class="text-lg font-semibold text-slate-100 mb-1">{{ t('planning.manualTitle') }}</h2>
      <p class="text-slate-500 text-sm mb-4">{{ t('planning.manualSubtitle') }}</p>
      <div v-if="manualLoadError" class="text-red-400 text-sm mb-4">{{ manualLoadError }}</div>
      <div v-else-if="productsWithCompositions.length === 0" class="text-slate-500 text-sm mb-4">
        {{ t('planning.noProductsWithCompositions') }}
      </div>
      <!-- Sempre mostra o formulário para o usuário escolher produto e quantidade -->
      <div class="flex flex-wrap items-end gap-3 mb-4">
        <div class="flex-1 min-w-[200px]">
          <label class="block text-slate-400 text-sm mb-1">{{ t('planning.selectProduct') }}</label>
          <select v-model.number="selectedProductId" class="input-enterprise w-full" :disabled="productsWithCompositions.length === 0">
            <option :value="null">{{ productsWithCompositions.length === 0 ? t('planning.noProductsWithCompositions') : t('products.selectIngredient') }}</option>
            <option v-for="p in productsWithCompositions" :key="p.id" :value="p.id">
              {{ p.name }} — {{ t('planning.maxAvailable', { n: maxProducibleMap[p.id] ?? 0 }) }}
            </option>
          </select>
        </div>
        <div class="w-32">
          <label class="block text-slate-400 text-sm mb-1">{{ t('planning.quantityPlaceholder') }}</label>
          <input
            v-model.number="manualQuantity"
            type="number"
            min="1"
            :max="selectedProductId ? (maxProducibleMap[selectedProductId] ?? 0) : undefined"
            class="input-enterprise w-full"
            :placeholder="selectedProductId ? t('planning.maxAvailable', { n: maxProducibleMap[selectedProductId] ?? 0 }) : ''"
            :disabled="productsWithCompositions.length === 0"
          />
        </div>
        <button type="button" class="btn-primary" :disabled="!canAddManual" @click="addManualRow">
          {{ t('planning.addToPlan') }}
        </button>
      </div>
      <div v-if="manualQuantityError" class="text-red-400 text-sm mb-2">{{ manualQuantityError }}</div>
      <div v-if="manualRows.length > 0" class="mb-4">
        <table class="w-full text-sm">
          <thead class="bg-slate-800 text-left">
            <tr>
              <th class="px-4 py-2 text-slate-400 font-medium">{{ t('planning.product') }}</th>
              <th class="px-4 py-2 text-slate-400 font-medium">{{ t('common.quantity') }}</th>
              <th class="px-4 py-2 text-slate-400 font-medium">{{ t('planning.unitPrice') }}</th>
              <th class="px-4 py-2 text-slate-400 font-medium text-right w-24">{{ t('common.actions') }}</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-slate-700">
            <tr v-for="(row, idx) in manualRows" :key="idx" class="hover:bg-slate-800/50">
              <td class="px-4 py-2 text-slate-100">{{ row.productName }}</td>
              <td class="px-4 py-2 text-slate-300">{{ row.quantity }}</td>
              <td class="px-4 py-2 font-mono text-indigo-400">{{ formatPrice(row.unitPrice) }}</td>
              <td class="px-4 py-2 text-right">
                <button type="button" class="text-red-400 hover:underline" @click="removeManualRow(idx)">{{ t('planning.remove') }}</button>
              </td>
            </tr>
          </tbody>
        </table>
        <div class="mt-3 flex items-center gap-4">
          <button type="button" class="btn-success" @click="calculateManualTotal">
            {{ t('planning.calculateManual') }}
          </button>
          <span v-if="manualTotalError" class="text-red-400 text-sm">{{ manualTotalError }}</span>
          <span v-else-if="manualTotal != null" class="text-emerald-400 font-semibold">
            {{ t('planning.manualTotal') }}: {{ formatPrice(manualTotal) }}
          </span>
        </div>
      </div>
    </div>

    <!-- Botão sugestão automática (algoritmo guloso) -->
    <div class="card-enterprise p-8 mb-8 text-center">
      <button
        type="button"
        class="btn-success inline-flex items-center gap-3 px-8 py-4 text-lg font-semibold rounded-xl disabled:opacity-60 disabled:cursor-not-allowed"
        :disabled="loading"
        @click="runOptimization"
      >
        <LoadingSpinner v-if="loading" size="sm" />
        <span v-else>⚡</span>
        <span>{{ loading ? t('planning.calculating') : t('planning.calculate') }}</span>
      </button>
    </div>

    <div v-if="error" class="card-enterprise p-4 mb-6 text-red-400 flex items-center gap-2">
      <span>{{ t('common.error') }}:</span>
      <span>{{ error }}</span>
    </div>

    <template v-if="result">
      <!-- Top 1, Top 2, Top 3 de maior retorno (sempre 3 cards) -->
      <div class="grid grid-cols-1 md:grid-cols-3 gap-4 mb-6">
        <div
          v-for="(slot, idx) in topThreeSlots"
          :key="'top' + idx"
          class="card-enterprise p-5 border-2"
          :class="[
            idx === 0 && 'border-amber-500/50 bg-amber-500/10',
            idx === 1 && 'border-slate-400/50 bg-slate-500/10',
            idx === 2 && 'border-amber-700/50 bg-amber-900/20',
          ]"
        >
          <p class="text-slate-400 text-sm font-medium mb-1">
            {{ idx === 0 ? t('planning.top1Return') : idx === 1 ? t('planning.top2Return') : t('planning.top3Return') }}
          </p>
          <template v-if="slot">
            <p class="text-slate-100 font-semibold truncate" :title="slot.productName">{{ slot.productName }}</p>
            <p class="text-slate-400 text-sm mt-1">{{ slot.quantityToProduce }} un. × {{ formatPrice(slot.unitPrice) }}</p>
            <p class="text-lg font-bold mt-2" :class="idx === 0 ? 'text-amber-400' : idx === 1 ? 'text-slate-300' : 'text-amber-600'">
              {{ formatPrice(slot.subtotalProfit) }}
            </p>
          </template>
          <p v-else class="text-slate-500 text-sm mt-1">—</p>
        </div>
      </div>

      <div class="card-enterprise p-6 mb-6 border-2 border-emerald-500/50 bg-emerald-500/10">
        <p class="text-slate-400 text-sm font-medium mb-1">{{ t('planning.estimatedTotal') }}</p>
        <p class="text-3xl font-bold text-emerald-400">{{ formatPrice(result.estimatedTotalProfit) }}</p>
      </div>

      <div class="card-enterprise overflow-hidden">
        <div class="px-6 py-4 border-b border-slate-700">
          <h2 class="text-lg font-semibold text-slate-100">{{ t('planning.suggestedProduction') }}</h2>
          <p class="text-slate-500 text-sm mt-1">{{ t('planning.suggestedSubtitle') }}</p>
        </div>
        <div v-if="result.suggestedProducts && result.suggestedProducts.length > 0">
          <table class="w-full">
            <thead class="bg-slate-800 text-left">
              <tr>
                <th class="px-6 py-4 text-slate-400 font-medium">{{ t('planning.product') }}</th>
                <th class="px-6 py-4 text-slate-400 font-medium">{{ t('common.quantity') }}</th>
                <th class="px-6 py-4 text-slate-400 font-medium">{{ t('planning.unitPrice') }}</th>
                <th class="px-6 py-4 text-slate-400 font-medium text-right">{{ t('planning.subtotal') }}</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-slate-700">
              <tr v-for="item in result.suggestedProducts" :key="item.productId" class="hover:bg-slate-800/50">
                <td class="px-6 py-4 font-medium text-slate-100">{{ item.productName }}</td>
                <td class="px-6 py-4 text-slate-300">{{ item.quantityToProduce }}</td>
                <td class="px-6 py-4 font-mono text-indigo-400">{{ formatPrice(item.unitPrice) }}</td>
                <td class="px-6 py-4 font-mono text-emerald-400 text-right">{{ formatPrice(item.subtotalProfit) }}</td>
              </tr>
            </tbody>
          </table>
        </div>
        <div v-else class="p-8 text-center text-slate-500">
          {{ t('planning.noSuggestions') }}
        </div>
      </div>
    </template>

    <div v-else-if="!loading && !error" class="card-enterprise p-8 text-center text-slate-500">
      {{ t('planning.runPrompt') }}
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { productionApi, productApi, ingredientApi } from '../api/client'
import LoadingSpinner from '../components/LoadingSpinner.vue'

const { t } = useI18n()
const loading = ref(false)
const error = ref(null)
const result = ref(null)

const productsWithCompositions = ref([])
const ingredientsList = ref([])
const manualLoadError = ref(null)
const maxProducibleMap = ref({})
const selectedProductId = ref(null)
const manualQuantity = ref(1)
const manualQuantityError = ref(null)
const manualRows = ref([])
const manualTotal = ref(null)
const manualTotalError = ref(null)

const topThreeSuggestions = computed(() => {
  if (!result.value?.suggestedProducts?.length) return []
  return result.value.suggestedProducts.slice(0, 3)
})

/** Sempre 3 slots: Top 1, Top 2, Top 3 (preenchidos ou null como placeholder) */
const topThreeSlots = computed(() => {
  const list = topThreeSuggestions.value
  return [list[0] ?? null, list[1] ?? null, list[2] ?? null]
})

function formatPrice(value) {
  if (value == null) return '0.00'
  return Number(value).toFixed(2)
}

function computeMaxProducible(products, ingredientsById) {
  const map = {}
  for (const p of products) {
    if (!p.compositions || p.compositions.length === 0) continue
    let max = Infinity
    for (const c of p.compositions) {
      const stock = Number(ingredientsById[c.ingredientId]?.stockQuantity ?? 0)
      const req = Number(c.requiredQuantity) || 1
      if (req <= 0) continue
      const possible = Math.floor(stock / req)
      if (possible < max) max = possible
    }
    map[p.id] = max === Infinity || max < 0 ? 0 : max
  }
  return map
}

function addManualRow() {
  manualQuantityError.value = null
  if (!selectedProductId.value) {
    manualQuantityError.value = t('planning.productRequired')
    return
  }
  const product = productsWithCompositions.value.find((p) => p.id === selectedProductId.value)
  if (!product) return
  const qty = Number(manualQuantity.value)
  const max = maxProducibleMap.value[product.id] ?? 0
  if (qty < 1 || qty > max) {
    manualQuantityError.value = t('planning.quantityExceedsStock', { n: max })
    return
  }
  manualRows.value.push({
    productId: product.id,
    productName: product.name,
    unitPrice: product.price,
    quantity: qty,
    compositions: product.compositions || [],
  })
  manualTotal.value = null
  manualTotalError.value = null
  manualQuantity.value = 1
}

function removeManualRow(index) {
  manualRows.value.splice(index, 1)
  manualTotal.value = null
  manualTotalError.value = null
}

function calculateManualTotal() {
  manualTotalError.value = null
  if (manualRows.value.length === 0) {
    manualTotal.value = null
    return
  }
  const ingredientsById = Object.fromEntries(ingredientsList.value.map((i) => [i.id, i]))
  const usage = {}
  for (const row of manualRows.value) {
    for (const c of row.compositions) {
      const key = c.ingredientId
      const need = Number(c.requiredQuantity) * row.quantity
      usage[key] = (usage[key] || 0) + need
    }
  }
  for (const [ingId, used] of Object.entries(usage)) {
    const stock = Number(ingredientsById[ingId]?.stockQuantity ?? 0)
    if (used > stock) {
      manualTotalError.value = t('planning.quantityExceedsStock', { n: 0 })
      manualTotal.value = null
      return
    }
  }
  manualTotal.value = manualRows.value.reduce(
    (sum, row) => sum + Number(row.unitPrice) * row.quantity,
    0
  )
}

const canAddManual = computed(() => {
  if (!selectedProductId.value) return false
  const qty = Number(manualQuantity.value)
  const max = maxProducibleMap.value[selectedProductId.value] ?? 0
  return qty >= 1 && qty <= max
})

async function loadManualData() {
  manualLoadError.value = null
  try {
    const [productsRes, ingredientsRes] = await Promise.all([
      productApi.getWithCompositions(),
      ingredientApi.getAll(),
    ])
    let products = productsRes.data || []
    const ingredients = ingredientsRes.data || []
    const withCompositions = products.filter((p) => p.compositions && p.compositions.length > 0)
    if (withCompositions.length === 0 && products.length > 0) {
      const withComps = await Promise.all(products.map((p) => productApi.getById(p.id)))
      products = withComps.map((r) => r.data).filter(Boolean)
    } else {
      products = withCompositions
    }
    productsWithCompositions.value = products.filter((p) => p.compositions && p.compositions.length > 0)
    ingredientsList.value = ingredients
    const byId = Object.fromEntries(ingredients.map((i) => [i.id, i]))
    maxProducibleMap.value = computeMaxProducible(productsWithCompositions.value, byId)
  } catch (e) {
    manualLoadError.value = e.response?.data?.message || e.message || t('dashboard.failedToLoad')
  }
}

async function runOptimization() {
  loading.value = true
  error.value = null
  result.value = null
  try {
    const { data } = await productionApi.getOptimalProduction()
    result.value = data
  } catch (e) {
    error.value = e.response?.data?.message || e.message || t('planning.optimizationFailed')
  } finally {
    loading.value = false
  }
}

onMounted(loadManualData)
</script>
