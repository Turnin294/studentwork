import request from '@/utils/request'

// 学生：提交请假
export function submitLeave(data) {
  return request({
    url: '/leave/student/submit',
    method: 'post',
    data
  })
}

// 学生：获取请假列表
export function getMyLeaves(query) {
  return request({
    url: '/leave/student/list',
    method: 'get',
    params: query
  })
}

// 教师：获取待审核请假
export function getPendingLeaves(query) {
  return request({
    url: '/leave/teacher/pending',
    method: 'get',
    params: query
  })
}

// 教师：审核请假
export function auditLeave(data) {
  // data: { leaveId, status, reason? }
  // 后端是 RequestParam，所以用 params 或者 transformRequest，这里推荐用 post + params (QueryString) 
  // 或者让后端改成 RequestBody。
  // 查看后端代码: @RequestParam Long leaveId... 是 QueryString 格式
  return request({
    url: '/leave/teacher/audit',
    method: 'post',
    params: data 
  })
}
