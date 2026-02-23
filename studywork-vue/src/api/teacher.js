import request from '@/utils/request'

// 审批列表
export function getAuditList() {
  return request({
    url: '/teacher/apply/list',
    method: 'get'
  })
}

// 审核
// data: { id: number, status: number } (1:通过, 2:驳回)
export function auditApply(data) {
  return request({
    url: '/teacher/apply/audit',
    method: 'post',
    data
  })
}

// 导出 Excel
export function exportApply() {
  return request({
    url: '/teacher/apply/export',
    method: 'get',
    responseType: 'blob'
  })
}

// 实习评分
export function evaluateApply(data) {
  return request({
    url: '/teacher/apply/evaluate',
    method: 'post',
    data
  })
}

// 获取实习总结详情 (教师端)
export function getTeacherSummaryDetail(applyId) {
  return request({
    url: `/teacher/summary/detail/${applyId}`,
    method: 'get'
  })
}

// 获取仪表盘统计
export function getTeacherDashboardStats() {
  return request({
    url: '/teacher/apply/dashboard/stats',
    method: 'get'
  })
}

// 获取仪表盘图表数据
export function getTeacherDashboardCharts() {
  return request({
    url: '/teacher/apply/dashboard/charts',
    method: 'get'
  })
}
