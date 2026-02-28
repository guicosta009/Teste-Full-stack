<template>
  <div class="min-h-screen flex">
    <!-- Sidebar -->
    <aside class="w-64 bg-slate-900 border-r border-slate-700 flex flex-col fixed h-full">
      <div class="p-6 border-b border-slate-700">
        <router-link to="/" class="text-lg font-bold text-slate-100 tracking-tight">
          {{ t('app.title') }}
        </router-link>
      </div>
      <nav class="flex-1 p-4 space-y-1">
        <router-link
          v-for="item in navItems"
          :key="item.path"
          :to="item.path"
          active-class="bg-indigo-500/20 text-indigo-400 border-indigo-500/50"
          class="flex items-center gap-3 px-4 py-3 rounded-lg text-slate-300 hover:bg-slate-800 hover:text-slate-100 border border-transparent transition-colors"
        >
          <span>{{ item.icon }}</span>
          <span>{{ t(item.labelKey) }}</span>
        </router-link>
      </nav>
      <div class="p-4 border-t border-slate-700 space-y-2">
        <p class="text-slate-500 text-xs">{{ t('language.label') }}</p>
        <div class="flex gap-2">
          <button
            type="button"
            :class="locale === 'pt' ? 'bg-indigo-500 text-white' : 'bg-slate-700 text-slate-300 hover:bg-slate-600'"
            class="px-3 py-1.5 rounded text-sm font-medium transition-colors"
            @click="setLocale('pt')"
          >
            {{ t('language.pt') }}
          </button>
          <button
            type="button"
            :class="locale === 'en' ? 'bg-indigo-500 text-white' : 'bg-slate-700 text-slate-300 hover:bg-slate-600'"
            class="px-3 py-1.5 rounded text-sm font-medium transition-colors"
            @click="setLocale('en')"
          >
            {{ t('language.en') }}
          </button>
        </div>
      </div>
      <footer class="p-4 border-t border-slate-700 text-slate-500 text-xs">
        {{ t('app.footer') }}
      </footer>
    </aside>
    <!-- Main content -->
    <main class="flex-1 ml-64 min-h-screen p-8">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { useI18n } from 'vue-i18n'
import { setLocale as persistLocale } from '../locales'

const { t, locale } = useI18n()

const navItems = [
  { path: '/', labelKey: 'nav.dashboard', icon: '📊' },
  { path: '/ingredients', labelKey: 'nav.rawMaterials', icon: '📦' },
  { path: '/products', labelKey: 'nav.products', icon: '🏭' },
  { path: '/planning', labelKey: 'nav.planning', icon: '🎯' },
]

function setLocale(loc) {
  locale.value = loc
  persistLocale(loc)
}
</script>
