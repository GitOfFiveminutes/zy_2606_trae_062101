import { defineStore } from 'pinia'
import { ref } from 'vue'
import request from '@/utils/request'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))

  const login = async (phone, password) => {
    const data = await request.post('/api/user/login', { phone, password })
    token.value = data.token
    userInfo.value = {
      userId: data.userId,
      phone: data.phone,
      nickname: data.nickname
    }
    localStorage.setItem('token', data.token)
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    return data
  }

  const register = async (phone, password, nickname) => {
    return await request.post('/api/user/register', { phone, password, nickname })
  }

  const logout = () => {
    token.value = ''
    userInfo.value = {}
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  const isLoggedIn = () => {
    return !!token.value
  }

  return { token, userInfo, login, register, logout, isLoggedIn }
})
