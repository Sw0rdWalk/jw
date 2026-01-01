import request from '@/utils/request'

// 查询所有班级列表（下拉框用）
export function getClassList() {
  return request({ url: '/class/list', method: 'get' })
}

// 分页查询班级（管理页面用）
export function getClassPage(query) {
  // 转换参数名：前端用page/size，后端用pageNum/pageSize
  const params = {
    ...query,
    page: query.page || query.pageNum || 1,
    size: query.size || query.pageSize || 10
  }
  delete params.pageNum
  delete params.pageSize
  return request({ url: '/class/page', method: 'get', params })
}

// 修正：补上 addClass
export function addClass(data) {
  return request({ url: '/class', method: 'post', data })
}

// 补齐：修改班级
export function updateClass(data) {
  return request({ url: '/class', method: 'put', data })
}

// 补齐：删除班级
export function deleteClass(id) {
  return request({ url: `/class/${id}`, method: 'delete' })
}