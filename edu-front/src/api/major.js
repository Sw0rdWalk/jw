import request from '@/utils/request'

export function getMajorPage(params) {
  // 转换参数名：前端用page/size，后端用pageNum/pageSize
  const queryParams = {
    ...params,
    pageNum: params.page || params.pageNum || 1,
    pageSize: params.size || params.pageSize || 10
  }
  delete queryParams.page
  delete queryParams.size
  return request.get('/major/page', { params: queryParams })
}

export function getMajorList(collegeId) {
  return request.get('/major/list', { params: { collegeId } })
}

export function getMajorById(id) {
  return request.get(`/major/${id}`)
}

export function addMajor(data) {
  return request.post('/major', data)
}

export function updateMajor(data) {
  return request.put('/major', data)
}

export function deleteMajor(id) {
  return request.delete(`/major/${id}`)
}
