import request from '@/utils/request'

// 用户列表
export function getUserPage(query) {
  return request({
    url: '/admin/user/page',
    method: 'get',
    params: query
  })
}

// 新增用户
export function addUser(data) {
  return request({
    url: '/admin/user/add',
    method: 'post',
    data
  })
}

// 修改用户
export function updateUser(id, data) {
  return request({
    url: `/admin/user/${id}`,
    method: 'put',
    data
  })
}

// 删除用户
export function removeUser(id) {
  return request({
    url: `/admin/user/${id}`,
    method: 'delete'
  })
}

// 重置密码
export function resetPassword(id) {
  return request({
    url: `/admin/user/reset-password/${id}`,
    method: 'post'
  })
}

// 导出用户
export function exportUsers() {
  return request({
    url: '/admin/user/export',
    method: 'get',
    responseType: 'blob'
  })
}

// 导入用户
export function importUsers(formData) {
  return request({
    url: '/admin/user/import',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 管理员仪表盘统计
export function getAdminDashboardStats() {
  return request({
    url: '/admin/user/dashboard/stats',
    method: 'get'
  })
}

// 管理员仪表盘图表
export function getAdminDashboardCharts() {
  return request({
    url: '/admin/user/dashboard/charts',
    method: 'get'
  })
}
