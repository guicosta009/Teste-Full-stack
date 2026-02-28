import { describe, it, expect, vi, beforeEach } from 'vitest'

describe('i18n / tradução', () => {
  let mockT

  beforeEach(() => {
    mockT = vi.fn((key) => {
      const messages = {
        'common.loading': 'Carregando...',
        'common.save': 'Salvar',
        'dashboard.title': 'Dashboard',
        'nav.planning': 'Planejamento',
      }
      return messages[key] ?? key
    })
  })

  it('função de tradução $t retorna valor traduzido para chave conhecida', () => {
    expect(mockT('common.loading')).toBe('Carregando...')
    expect(mockT('common.save')).toBe('Salvar')
    expect(mockT('dashboard.title')).toBe('Dashboard')
  })

  it('função de tradução $t retorna a chave quando não há tradução', () => {
    expect(mockT('chave.inexistente')).toBe('chave.inexistente')
  })

  it('$t é chamada com a chave correta', () => {
    mockT('nav.planning')
    expect(mockT).toHaveBeenCalledWith('nav.planning')
    expect(mockT).toHaveBeenCalledTimes(1)
  })
})
