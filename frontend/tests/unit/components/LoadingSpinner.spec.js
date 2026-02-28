import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import LoadingSpinner from '@/components/LoadingSpinner.vue'

describe('LoadingSpinner', () => {
  it('renderiza corretamente quando show é true', () => {
    const wrapper = mount(LoadingSpinner, {
      props: { show: true },
    })
    expect(wrapper.find('.flex.items-center').exists()).toBe(true)
    expect(wrapper.find('svg').exists()).toBe(true)
  })

  it('não renderiza o conteúdo quando show é false', () => {
    const wrapper = mount(LoadingSpinner, {
      props: { show: false },
    })
    expect(wrapper.find('.flex.items-center').exists()).toBe(false)
  })

  it('exibe o label quando passado e show é true', () => {
    const wrapper = mount(LoadingSpinner, {
      props: { show: true, label: 'Carregando...' },
    })
    expect(wrapper.text()).toContain('Carregando...')
  })
})
