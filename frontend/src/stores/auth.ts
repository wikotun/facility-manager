import { defineStore } from 'pinia'
import { api, getToken, setToken } from '../api/client'
import type { User } from '../api/types'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    user: null as User | null,
    loading: true,
  }),
  getters: {
    isLeadership: (state) => state.user?.role === 'LEADERSHIP' || state.user?.role === 'ADMIN',
  },
  actions: {
    async init() {
      if (!getToken()) {
        this.loading = false
        return
      }
      try {
        this.user = await api<User>('/auth/me')
      } catch {
        setToken(null)
      } finally {
        this.loading = false
      }
    },
    async login(email: string, password: string) {
      const res = await api<{ token: string; user: User }>('/auth/login', {
        method: 'POST',
        body: JSON.stringify({ email, password }),
      })
      setToken(res.token)
      this.user = res.user
    },
    logout() {
      setToken(null)
      this.user = null
    },
  },
})
