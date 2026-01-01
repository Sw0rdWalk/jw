import request from '@/utils/request'

export function getClassUnitPage(query) {
    const params = {
        ...query,
        page: query.page || query.pageNum || 1,
        size: query.size || query.pageSize || 10
    }
    delete params.pageNum
    delete params.pageSize
    return request({ url: '/class-unit/page', method: 'get', params })
}

export function addClassUnit(data) {
    return request({ url: '/class-unit', method: 'post', data })
}

export function updateClassUnit(data) {
    return request({ url: '/class-unit', method: 'put', data })
}

export function deleteClassUnit(id) {
    return request({ url: `/class-unit/${id}`, method: 'delete' })
}

export function getClassUnitById(id) {
    return request({ url: `/class-unit/${id}`, method: 'get' })
}

export function getClassUnitList(params) {
    return request({ url: '/class-unit/list', method: 'get', params })
}
