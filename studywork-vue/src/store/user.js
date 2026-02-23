import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getUnreadCount } from '@/api/message'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const roleId = ref(localStorage.getItem('roleId') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))
  const unreadCount = ref(0) // 新增：未读消息数

  const setLoginInfo = (data) => {
    token.value = data.token
    roleId.value = data.roleId
    userInfo.value = {
      username: data.username,
      realName: data.realName
    }
    localStorage.setItem('token', data.token)
    localStorage.setItem('roleId', data.roleId)
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    fetchUnreadInfo() // 登录时获取未读数
  }

  const logout = () => {
    token.value = ''
    roleId.value = ''
    userInfo.value = null
    unreadCount.value = 0
    localStorage.removeItem('token')
    localStorage.removeItem('roleId')
    localStorage.removeItem('userInfo')
  }

  // 新增：获取未读数 Action
  const fetchUnreadInfo = async () => {
    if (!token.value) return
    try {
      const count = await getUnreadCount()
      unreadCount.value = count || 0
    } catch (error) {
      console.error(error)
    }
  }

  return {
    token,
    roleId,
    userInfo,
    unreadCount,
    setLoginInfo,
    logout,
    fetchUnreadInfo
  }
})