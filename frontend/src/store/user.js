import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    role: localStorage.getItem('role') || '',
    name: localStorage.getItem('name') || '',
    userId: localStorage.getItem('userId') || ''
  }),
  actions: {
    setLogin(data) {
      this.token = data.token
      this.role = data.role
      this.name = data.name
      this.userId = String(data.userId)
      localStorage.setItem('token', this.token)
      localStorage.setItem('role', this.role)
      localStorage.setItem('name', this.name)
      localStorage.setItem('userId', this.userId)
    },
    logout() {
      this.token = ''
      this.role = ''
      this.name = ''
      this.userId = ''
      localStorage.removeItem('token')
      localStorage.removeItem('role')
      localStorage.removeItem('name')
      localStorage.removeItem('userId')
    }
  }
})
