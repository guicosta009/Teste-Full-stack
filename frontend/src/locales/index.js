import { createI18n } from 'vue-i18n'
import en from './en.json'
import pt from './pt.json'

const savedLocale = localStorage.getItem('locale') || 'pt'

export const i18n = createI18n({
  legacy: false,
  locale: savedLocale,
  fallbackLocale: 'en',
  messages: { en, pt },
})

export function setLocale(locale) {
  i18n.global.locale.value = locale
  localStorage.setItem('locale', locale)
}
