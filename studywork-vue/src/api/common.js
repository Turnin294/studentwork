import request from '@/utils/request'

// 获取公告列表
export function getNoticePage(query) {
  return request({
    url: '/common/notice/page',
    method: 'get',
    params: query
  })
}

// 发布公告 (Teacher/Admin)
export function addNotice(data) {
  return request({
    url: '/common/notice/add',
    method: 'post',
    data
  })
}

// 删除公告 (Teacher/Admin)
export function deleteNotice(id) {
  return request({
    url: `/common/notice/${id}`,
    method: 'delete'
  })
}

// 文件上传
export function uploadFile(formData) {
  return request({
    url: '/common/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}