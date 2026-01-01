import request from '@/utils/request'

// 更新个人资料
export function updateProfile(data) {
    return request({
        url: '/user/profile',
        method: 'put',
        data
    })
}

// 修改密码
export function updatePassword(data) {
    return request({
        url: '/user/password',
        method: 'put',
        data
    })
}

// 获取当前用户详细信息
export function getCurrentUserInfo() {
    return request({
        url: '/user/info',
        method: 'get'
    })
}
