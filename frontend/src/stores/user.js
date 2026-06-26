import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

const clearStoredUser = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('username')
  localStorage.removeItem('role')
  localStorage.removeItem('realName')
  localStorage.removeItem('company')
}

const isExpiredOrInvalid = (token) => {
  if (!token) return true
  const parts = token.split('.')
  if (parts.length !== 3) return true
  try {
    const base64 = parts[1].replace(/-/g, '+').replace(/_/g, '/')
    const padded = base64.padEnd(base64.length + (4 - base64.length % 4) % 4, '=')
    const payload = JSON.parse(atob(padded))
    return payload.exp ? Date.now() >= payload.exp * 1000 : false
  } catch (e) {
    return true
  }
}

export const useUserStore = defineStore('user', () => {
  const storedToken = localStorage.getItem('token') || ''
  const hasValidStoredToken = !isExpiredOrInvalid(storedToken)
  if (!hasValidStoredToken) {
    clearStoredUser()
  }

  const token = ref(hasValidStoredToken ? storedToken : '')
  const username = ref(localStorage.getItem('username') || '')
  const role = ref(localStorage.getItem('role') || '')
  const realName = ref(localStorage.getItem('realName') || '')
  const company = ref(localStorage.getItem('company') || '')

  const isLoggedIn = computed(() => !!token.value)

  const roleLabel = computed(() => {
    const map = {
      farmer: '农户',
      processor: '加工企业',
      logistics: '物流企业',
      seller: '销售商',
      consumer: '消费者',
      regulator: '监管方'
    }
    return map[role.value] || '未知'
  })

  function login(data) {
    token.value = data.token
    username.value = data.username
    role.value = data.role
    realName.value = data.realName || ''
    company.value = data.company || ''
    localStorage.setItem('token', data.token)
    localStorage.setItem('username', data.username)
    localStorage.setItem('role', data.role)
    localStorage.setItem('realName', data.realName || '')
    localStorage.setItem('company', data.company || '')
  }

  function logout() {
    token.value = ''
    username.value = ''
    role.value = ''
    realName.value = ''
    company.value = ''
    clearStoredUser()
  }

  return { token, username, role, realName, company, isLoggedIn, roleLabel, login, logout }
})
