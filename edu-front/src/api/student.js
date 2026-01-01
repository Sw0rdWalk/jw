import request from '@/utils/request'

// 分页查询学生
export function getStudentPage(query) {
  // 转换参数名：前端用page/size，后端用pageNum/pageSize
  const params = {
    ...query,
    pageNum: query.page || query.pageNum || 1,
    pageSize: query.size || query.pageSize || 10
  }
  delete params.page
  delete params.size
  return request({
    url: '/student/page',
    method: 'get',
    params
  })
}

// 新增学生 (对应你报错的 addStudent)
export function addStudent(data) {
  return request({
    url: '/student',
    method: 'post',
    data
  })
}

// 修改学生
export function updateStudent(data) {
  return request({
    url: '/student',
    method: 'put',
    data
  })
}

// 删除学生
export function deleteStudent(id) {
  return request({
    url: `/student/${id}`,
    method: 'delete'
  })
}