import request from '@/utils/request'

// 企业确认协议
export function confirmAgreement(id) {
  return request({
    url: '/agreement/confirm',
    method: 'post',
    params: { id }
  })
}

// 企业给学生评分
export function companyEvaluate(data) {
  return request({
    url: '/company/evaluate',
    method: 'post',
    data
  })
}

// 企业端仪表盘图表数据
export function getCompanyDashboardCharts() {
  return request({
    url: '/company/dashboard/charts',
    method: 'get'
  })
}
