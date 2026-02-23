import request from '@/utils/request'

// 学生打卡
export function signAttendance(data) {
  return request({
    url: '/attendance/sign',
    method: 'post',
    data
  })
}

// 获取我的考勤记录
export function getMyAttendance(query) {
  return request({
    url: '/attendance/my',
    method: 'get',
    params: query
  })
}

// 教师：获取考勤统计列表
export function getTeacherAttendanceList(query) {
  return request({
    url: '/attendance/teacher/list',
    method: 'get',
    params: query
  })
}

// 导出考勤
export function exportAttendance() {
  return request({
    url: '/attendance/teacher/export',
    method: 'get',
    responseType: 'blob'
  })
}
