import request from '@/utils/request'

export function getClassroomPage(params) {
  // 转换参数名：前端用page/size，后端用pageNum/pageSize
  const queryParams = {
    ...params,
    page: params.page || params.pageNum || 1,
    size: params.size || params.pageSize || 10
  }
  delete queryParams.pageNum
  delete queryParams.pageSize
  return request.get('/classroom/page', { params: queryParams })
}

export function getClassroomList() {
  return request.get('/classroom/list')
}

export function getClassroomById(id) {
  return request.get(`/classroom/${id}`)
}

export function addClassroom(data) {
  return request.post('/classroom', data)
}

export function updateClassroom(data) {
  return request.put('/classroom', data)
}

export function deleteClassroom(id) {
  return request.delete(`/classroom/${id}`)
}
