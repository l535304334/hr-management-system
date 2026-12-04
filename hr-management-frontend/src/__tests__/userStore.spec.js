import { describe, it, expect, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useUserStore } from '@/stores/user'

describe('useUserStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    localStorage.clear()
  })

  it('initializes with empty token and userInfo', () => {
    const store = useUserStore()
    expect(store.token).toBe('')
    expect(store.userInfo).toEqual({})
  })

  it('sets and persists token', () => {
    const store = useUserStore()
    store.setToken('test-token-123')
    expect(store.token).toBe('test-token-123')
    expect(localStorage.getItem('token')).toBe('test-token-123')
  })

  it('sets and persists userInfo', () => {
    const store = useUserStore()
    const info = { userId: 1, username: 'admin', name: '管理员', roles: ['ADMIN'] }
    store.setUserInfo(info)
    expect(store.userInfo).toEqual(info)
    expect(JSON.parse(localStorage.getItem('userInfo'))).toEqual(info)
  })

  it('clears data on logout', () => {
    const store = useUserStore()
    store.setToken('test-token')
    store.setUserInfo({ userId: 1, username: 'admin' })
    store.logout()
    expect(store.token).toBe('')
    expect(store.userInfo).toEqual({})
    expect(localStorage.getItem('token')).toBeNull()
    expect(localStorage.getItem('userInfo')).toBeNull()
  })

  it('handles corrupted localStorage userInfo gracefully', () => {
    localStorage.setItem('userInfo', '{corrupted-json')
    const store = useUserStore()
    expect(store.userInfo).toEqual({})
  })
})
