import request from '@/utils/request'

// 普通分页查询
export function getScorePage(query) {
  // 转换参数名：前端用page/size，后端用pageNum/pageSize
  const params = {
    ...query,
    page: query.page || query.pageNum || 1,
    size: query.size || query.pageSize || 10
  }
  delete params.pageNum
  delete params.pageSize
  return request({ url: '/score/page', method: 'get', params })
}

// 修正：补上 getTeacherScorePage (专门给教师用的查询接口)
export function getTeacherScorePage(query) {
  // 转换参数名：前端用page/size，后端用pageNum/pageSize
  const params = {
    ...query,
    page: query.page || query.pageNum || 1,
    size: query.size || query.pageSize || 10
  }
  delete params.pageNum
  delete params.pageSize
  return request({
    url: '/score/teacher/page',
    method: 'get',
    params
  })
}

export function getTeacherCourses(semesterId) {
  return request({
    url: '/score/teacher/courses',
    method: 'get',
    params: { semesterId }
  })
}

// 补上学生查询
export function getMyScorePage(query) {
  // 转换参数名：前端用page/size，后端用pageNum/pageSize
  const params = {
    ...query,
    page: query.page || query.pageNum || 1,
    size: query.size || query.pageSize || 10
  }
  delete params.pageNum
  delete params.pageSize
  return request({ url: '/score/my', method: 'get', params })
}

// 补上录入/修改/删除
export function addScore(data) {
  return request({ url: '/score', method: 'post', data })
}
export function updateScore(data) {
  return request({ url: '/score', method: 'put', data })
}
export function deleteScore(id) {
  return request({ url: `/score/${id}`, method: 'delete' })
}
export function exportScoreExcel(params) {
  return request({ url: '/score/export', method: 'get', params, responseType: 'blob' })
}