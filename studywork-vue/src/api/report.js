import request from '@/utils/request'

// --- 学生端 ---

// 获取我的周报列表
export function getMyReports() {
  return request({
    url: '/student/report/list',
    method: 'get'
  })
}

// 提交周报
export function submitReport(data) {
  return request({
    url: '/student/report/submit',
    method: 'post',
    data
  })
}

// 修改周报
export function updateReport(id, data) {
  return request({
    url: `/student/report/${id}`,
    method: 'put',
    data
  })
}

// 删除周报
export function deleteReport(id) {
  return request({
    url: `/student/report/${id}`,
    method: 'delete'
  })
}

// 导出我的周报
export function exportMyReports() {
  return request({
    url: '/student/report/export',
    method: 'get',
    responseType: 'blob'
  })
}

// --- 教师端 ---

// 获取所有学生的周报
export function getTeacherReports() {
  return request({
    url: '/teacher/report/list',
    method: 'get'
  })
}

// 导出学生周报
export function exportTeacherReports() {
  return request({
    url: '/teacher/report/export',
    method: 'get',
    responseType: 'blob'
  })
}

// 一键催更
export function remindReports() {
  return request({
    url: '/teacher/report/remind',
    method: 'post'
  })
}
