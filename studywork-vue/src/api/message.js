import request from '@/utils/request'

// 获取我的消息列表
export function getMyMessages(query) {
  return request({
    url: '/student/message/list',
    method: 'get',
    params: query
  })
}

// 标记单条消息为已读
export function readMessage(id) {
  return request({
    url: `/student/message/read/${id}`,
    method: 'post'
  })
}

// 获取未读消息数量
export function getUnreadCount() {
  return request({
    url: '/student/message/unread-count',
    method: 'get'
  })
}
