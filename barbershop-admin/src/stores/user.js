import { defineStore } from 'pinia'
import { ref } from 'vue'
import { adminLogin, getAdminInfo, adminLogout } from '@/api/login'
import { ElMessage } from 'element-plus'
import router from '@/router'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)

  // 登录
  const login = async (username, password) => {
    const data = await adminLogin({ username, password })
    token.value = data.token
    userInfo.value = {
      id: data.userId,
      username: data.username,
      role: data.role
    }
    localStorage.setItem('token', data.token)
    return data
  }

  // 获取用户信息
  const fetchUserInfo = async () => {
    if (!token.value) return
    try {
      const data = await getAdminInfo()
      userInfo.value = data
    } catch (e) {
      logout()
    }
  }

  // 退出
  const logout = async () => {
    try {
      await adminLogout()
    } catch (e) {
      // 忽略错误
    }
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    router.push('/login')
    ElMessage.success('已退出登录')
  }

  return { token, userInfo, login, fetchUserInfo, logout }
})
