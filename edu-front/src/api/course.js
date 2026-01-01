import request from '@/utils/request'

export function getCoursePage(query) {
  // 转换参数名：前端用page/size，后端用pageNum/pageSize
  const params = {
    ...query,
    page: query.page || query.pageNum || 1,
    size: query.size || query.pageSize || 10
  }
  delete params.pageNum
  delete params.pageSize
  return request({ url: '/course/page', method: 'get', params })
}

export function addCourse(data) {
  return request({ url: '/course', method: 'post', data })
}

export function updateCourse(data) {
  return request({ url: '/course', method: 'put', data })
}

export function deleteCourse(id) {
  return request({ url: `/course/${id}`, method: 'delete' })
}

export function getCourseList(params) {
  return request({ url: '/course/list', method: 'get', params })
}