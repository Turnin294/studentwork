import request from '@/utils/request'

// 分页获取操作日志
export function getOperLogPage(query) {
  return request({
    url: '/admin/user/log/page',
    method: 'get',
    params: query
  })
}

// 删除日志 (可选)
export function deleteOperLog(id) {
  return request({
    url: `/admin/monitor/operlog/${id}`,
    method: 'delete'
  })
}

// 清空日志 (可选)
export function clearOperLog() {
  return request({
    url: '/admin/monitor/operlog/clean',
    method: 'delete'
  })
}
