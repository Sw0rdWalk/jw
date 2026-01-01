import request from '@/utils/request'

// 考试计划 API
export function getExamPlanPage(params) {
    return request({
        url: '/exam/plan/page',
        method: 'get',
        params
    })
}

export function addExamPlan(data) {
    return request({
        url: '/exam/plan',
        method: 'post',
        data
    })
}

export function updateExamPlan(data) {
    return request({
        url: '/exam/plan',
        method: 'put',
        data
    })
}

export function deleteExamPlan(id) {
    return request({
        url: `/exam/plan/${id}`,
        method: 'delete'
    })
}

// 考试任务 API
export function initExamTasks(planId) {
    return request({
        url: `/exam/task/init/${planId}`,
        method: 'post'
    })
}

export function getExamTaskList(planId) {
    return request({
        url: `/exam/task/list/${planId}`,
        method: 'get'
    })
}

export function updateExamTask(data) {
    return request({
        url: '/exam/task',
        method: 'put',
        data
    })
}

// 考场编排 API
export function getArrangements(taskId) {
    return request({
        url: `/exam/arrangement/list/${taskId}`,
        method: 'get'
    })
}

export function addArrangement(data) {
    return request({
        url: '/exam/arrangement',
        method: 'post',
        data
    })
}

export function deleteArrangement(id) {
    return request({
        url: `/exam/arrangement/${id}`,
        method: 'delete'
    })
}

export function distributeStudents(taskId) {
    return request({
        url: `/exam/student/distribute/${taskId}`,
        method: 'post'
    })
}

export function getMyExams() {
    return request({
        url: '/exam/my',
        method: 'get'
    })
}

// 监考管理 API
export function getInvigilators(arrangementId) {
    return request({
        url: `/exam/invigilator/list/${arrangementId}`,
        method: 'get'
    })
}

export function addInvigilator(data) {
    return request({
        url: '/exam/invigilator',
        method: 'post',
        data
    })
}

export function deleteInvigilator(id) {
    return request({
        url: `/exam/invigilator/${id}`,
        method: 'delete'
    })
}
