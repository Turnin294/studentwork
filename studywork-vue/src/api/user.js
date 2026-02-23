import request from '@/utils/request'

// 获取个人信息
export function getProfile() {
  return request({
    url: '/user/profile/info',
    method: 'get'
  })
}

// 修改个人资料
export function updateProfile(data) {
  return request({
    url: '/user/profile/update',
    method: 'post',
    data
  })
}

// 修改密码
export function changePassword(data) {
  return request({
    url: '/user/password/change',
    method: 'post',
    data
  })
}
