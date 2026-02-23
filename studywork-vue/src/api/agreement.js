import request from '@/utils/request'

// 学生：提交协议
export function submitAgreement(data) {
  return request({
    url: '/agreement/submit',
    method: 'post',
    data
  })
}

// 学生/教师：获取协议列表
export function getAgreementList() {
  return request({
    url: '/agreement/list',
    method: 'get'
  })
}

// 教师：审核协议
export function auditAgreement(data) {
  // data: { id, status, remark }
  return request({
    url: '/agreement/audit',
    method: 'post',
    data
  })
}
