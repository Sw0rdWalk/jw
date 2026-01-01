import request from '@/utils/request'

export function getSemesterPage(params) {
  // 转换参数名：前端用page/size，后端用pageNum/pageSize
  const queryParams = {
    ...params,
    page: params.page || params.pageNum || 1,
    size: params.size || params.pageSize || 10
  }
  delete queryParams.pageNum
  delete queryParams.pageSize
  return request.get('/semester/page', { params: queryParams })
}

export function getSemesterList() {
  return request.get('/semester/list')
}

export function getCurrentSemester() {
  return request.get('/semester/current')
}

export function getSemesterById(id) {
  return request.get(`/semester/${id}`)
}

export function addSemester(data) {
  return request.post('/semester', data)
}

export function updateSemester(data) {
  return request.put('/semester', data)
}

export function setCurrentSemester(id) {
  return request.put(`/semester/current/${id}`)
}

export function deleteSemester(id) {
  return request.delete(`/semester/${id}`)
}
