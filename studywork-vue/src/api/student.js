import request from '@/utils/request'

// 获取岗位列表
// query: { keyword: string, page: number, size: number }
export function getJobList(query) {
  return request({
    url: '/student/job/list',
    method: 'get',
    params: query
  })
}

// 申请岗位
// data: { jobId: number, reason: string }
export function applyJob(data) {
  return request({
    url: '/student/job/apply',
    method: 'post',
    data
  })
}

// 获取我的申请记录
export function getApplyHistory() {
  return request({
    url: '/student/apply/list',
    method: 'get'
  })
}

// 自主提交申请
export function submitSelfApply(data) {
  return request({
    url: '/student/apply/submit',
    method: 'post',
    data
  })
}

// 修改申请
export function updateApply(id, data) {
  return request({
    url: `/student/apply/${id}`,
    method: 'put',
    data
  })
}

// 撤销/删除申请
export function withdrawApply(id) {
  return request({
    url: `/student/apply/${id}`,
    method: 'delete'
  })
}

// 提交实习总结
export function submitStudentSummary(data) {
  return request({
    url: '/student/summary/submit',
    method: 'post',
    data
  })
}

// 获取实习总结详情 (学生端)
export function getStudentSummaryDetail(applyId) {
  return request({
    url: `/student/summary/detail/${applyId}`,
    method: 'get'
  })
}

