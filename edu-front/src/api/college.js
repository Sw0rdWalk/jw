import request from '@/utils/request'

export function getCollegePage(params) {
  // 转换参数名：前端用page/size，后端用pageNum/pageSize
  const queryParams = {
    ...params,
    pageNum: params.page || params.pageNum || 1,
    pageSize: params.size || params.pageSize || 10
  }
  delete queryParams.page
  delete queryParams.size
  return request.get('/college/page', { params: queryParams })
}

export function getCollegeList() {
  return request.get('/college/list')
}

export function getCollegeById(id) {
  return request.get(`/college/${id}`)
}

export function addCollege(data) {
  return request.post('/college', data)
}

export function updateCollege(data) {
  return request.put('/college', data)
}

export function deleteCollege(id) {
  return request.delete(`/college/${id}`)
}
