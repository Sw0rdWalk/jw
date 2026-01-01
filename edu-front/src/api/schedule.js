import request from '@/utils/request'

/**
 * 添加课表记录（管理员）
 */
export function addSchedule(data) {
    return request({
        url: '/schedule',
        method: 'post',
        data
    })
}

/**
 * 更新课表记录（管理员）
 */
export function updateSchedule(data) {
    return request({
        url: '/schedule',
        method: 'put',
        data
    })
}

/**
 * 删除课表记录（管理员）
 */
export function deleteSchedule(id) {
    return request({
        url: `/schedule/${id}`,
        method: 'delete'
    })
}

/**
 * 学生查询本人课表
 */
export function getStudentSchedule(semesterId) {
    return request({
        url: '/schedule/student',
        method: 'get',
        params: { semesterId }
    })
}

/**
 * 教师查询本人课表
 */
export function getTeacherSchedule(semesterId) {
    return request({
        url: '/schedule/teacher',
        method: 'get',
        params: { semesterId }
    })
}

/**
 * 管理员按班级查询课表
 */
export function getClassSchedule(classId, semesterId) {
    return request({
        url: '/schedule/class',
        method: 'get',
        params: { classId, semesterId }
    })
}

/**
 * 管理员查询所有课表
 */
export function getAllSchedules(semesterId) {
    return request({
        url: '/schedule/all',
        method: 'get',
        params: { semesterId }
    })
}
