import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  let parsed = {}
  try { parsed = JSON.parse(localStorage.getItem('userInfo') || '{}') } catch (e) { parsed = {} }
  const userInfo = ref(parsed)

  // 设置用户信息
  function setUserInfo(data) {
    token.value = data.token
    userInfo.value = {
      userName: data.userName,
      role: data.role
    }
    localStorage.setItem('token', data.token)
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
  }

  // 退出登录
  function logout() {
    token.value = ''
    userInfo.value = {}
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }

  return {
    token,
    userInfo,
    setUserInfo,
    logout
  }
})
