import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { loginApi } from '@/api/auth'

const STORAGE_KEY = 'scenic_user'

function readCachedUser() {
  try {
    return JSON.parse(localStorage.getItem(STORAGE_KEY) || 'null')
  } catch (e) {
    localStorage.removeItem(STORAGE_KEY)
    return null
  }
}

export const useAuthStore = defineStore('auth', () => {
  const user = ref(readCachedUser())

  const isLoggedIn = computed(() => !!user.value)
  const role = computed(() => user.value?.role || '')
  const isAdmin = computed(() => role.value === 'ADMIN')

  function setUser(data) {
    user.value = data || null
    if (data) {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(data))
    } else {
      localStorage.removeItem(STORAGE_KEY)
    }
  }

  async function login(form) {
    const data = await loginApi({ username: form.username.trim(), password: form.password })
    setUser(data)
    return data
  }

  // 初版：仅清空本地缓存的用户信息
  function logout() {
    setUser(null)
  }

  return { user, isLoggedIn, role, isAdmin, login, logout, setUser }
})
