import { reactive } from 'vue'

export const store = reactive({
  user: JSON.parse(localStorage.getItem('user') || 'null'),
  
  login(user) {
    this.user = user
    localStorage.setItem('user', JSON.stringify(user))
  },
  
  logout() {
    this.user = null
    localStorage.removeItem('user')
  },
  
  get isAdmin() {
    return this.user && this.user.role === 'ADMIN'
  }
})
