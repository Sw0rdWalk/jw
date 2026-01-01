import request from '@/utils/request'

/**
 * 提交请假申请
 */
export function submitLeaveRequest(data) {
    return request({
        url: '/leave',
        method: 'post',
        data
    })
}

/**
 * 查询我的请假记录
 */
export function getMyLeaveRequests(params) {
    return request({
        url: '/leave/my',
        method: 'get',
        params
    })
}

/**
 * 管理员查询所有请假申请
 */
export function getAllLeaveRequests(params) {
    return request({
        url: '/leave/all',
        method: 'get',
        params
    })
}

/**
 * 审核请假申请
 */
export function reviewLeaveRequest(data) {
    return request({
        url: '/leave/review',
        method: 'put',
        data
    })
}

/**
 * 撤销请假申请
 */
export function cancelLeaveRequest(id) {
    return request({
        url: `/leave/${id}`,
        method: 'delete'
    })
}
