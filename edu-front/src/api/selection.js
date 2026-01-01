import request from '@/utils/request'

// 基础分页查询
export function getSelectionPage(query) {
  // 转换参数名：前端用page/size，后端用pageNum/pageSize
  const params = {
    ...query,
    page: query.page || query.pageNum || 1,
    size: query.size || query.pageSize || 10
  }
  delete params.pageNum
  delete params.pageSize
  return request({ url: '/selection/page', method: 'get', params })
}

// 修正：补上 pickCourse (学生选课动作)
export function pickCourse(data) {
  return request({
    url: '/selection',
    method: 'post',
    data
  })
}

// 补齐其他可能需要的名字
export function addSelection(data) { return pickCourse(data) }
export function selectCourse(data) { return pickCourse(data) }

// 获取学生可选课程
export function getAvailableCourses(params) {
  // 转换参数名：前端用page/size，后端用pageNum/pageSize
  const queryParams = {
    ...params,
    page: params.page || params.pageNum || 1,
    size: params.size || params.pageSize || 10
  }
  delete queryParams.pageNum
  delete queryParams.pageSize
  return request({ url: '/course/available', method: 'get', params: queryParams })
}

// 删除/退选
export function deleteSelection(id) {
  return request({ url: `/selection/${id}`, method: 'delete' })
}

export function getStudentPage(query) {
  const params = {
    ...query,
    page: query.page || query.pageNum || 1,
    size: query.size || query.pageSize || 10
  }
  delete params.pageNum
  delete params.pageSize
  return request({ url: '/student/page', method: 'get', params })
}