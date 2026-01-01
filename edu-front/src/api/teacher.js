import request from '@/utils/request'

export function getTeacherPage(params) {
  // 转换参数名：前端用page/size，后端用pageNum/pageSize
  const queryParams = {
    ...params,
    pageNum: params.page || params.pageNum || 1,
    pageSize: params.size || params.pageSize || 10
  }
  delete queryParams.page
  delete queryParams.size
  return request.get('/teacher/page', { params: queryParams })
}

export function getTeacherList(collegeId) {
  return request.get('/teacher/list', { params: { collegeId } })
}

export function getTeacherById(id) {
  return request.get(`/teacher/${id}`)
}

export function addTeacher(data) {
  return request.post('/teacher', data)
}

export function updateTeacher(data) {
  return request.put('/teacher', data)
}

export function deleteTeacher(id) {
  return request.delete(`/teacher/${id}`)
}
