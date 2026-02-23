import request from '@/utils/request'

// 获取岗位分页列表
export function getJobPage(query) {
  return request({
    url: '/teacher/job/list', // 修正路径 page -> list
    method: 'get',
    params: query
  })
}

// 发布岗位
export function addJob(data) {
  return request({
    url: '/teacher/job/add',
    method: 'post',
    data
  })
}

// 修改岗位
// 后端现在是 POST /teacher/job/update (RequestBody)
export function updateJob(id, data) {
  // 注意：后端 updateJob(InternJobDTO) 里应该包含 id，但 DTO 之前定义里没 id
  // 我们假设后端 DTO 加了 id，或者 data 里已经有了。
  // 前端之前是 PUT /teacher/job/{id}，现在改为适配后端 POST
  return request({
    url: '/teacher/job/update',
    method: 'post',
    data: { ...data, id } // 确保 id 传进去
  })
}

// 删除岗位
// 后端是 POST /teacher/job/delete?id=xxx
export function removeJob(id) {
  return request({
    url: '/teacher/job/delete',
    method: 'post',
    params: { id }
  })
}

// 更新状态 (停止/开启)
export function updateJobStatus(id, status) {
  return request({
    url: '/teacher/job/status',
    method: 'post',
    params: { id, status }
  })
}