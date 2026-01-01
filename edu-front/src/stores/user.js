import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  // 1. 初始化时，同时从本地存储读取 token 和 userInfo
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))
  const role = ref(localStorage.getItem('role') || '')

  const setToken = (newToken) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const setUserInfo = (info) => {
    userInfo.value = info
    role.value = info.role
    // 2. 关键：必须把整个用户信息和角色存入持久化存储，否则刷新就没了
    localStorage.setItem('role', info.role)
    localStorage.setItem('userInfo', JSON.stringify(info))
  }

  const logout = () => {
    token.value = ''
    userInfo.value = {}
    role.value = ''
    // 3. 退出时彻底清空，防止权限残留
    localStorage.clear() 
  }

  return { token, userInfo, role, setToken, setUserInfo, logout }
})