import { defineStore } from 'pinia'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('review_pilot_token') || '',
    user: JSON.parse(localStorage.getItem('review_pilot_user') || 'null')
  }),
  actions: {
    setLogin(payload) {
      this.token = payload.token
      this.user = payload.user
      localStorage.setItem('review_pilot_token', payload.token)
      localStorage.setItem('review_pilot_user', JSON.stringify(payload.user))
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('review_pilot_token')
      localStorage.removeItem('review_pilot_user')
    }
  }
})
