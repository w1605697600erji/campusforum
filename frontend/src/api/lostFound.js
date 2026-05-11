import request from '@/utils/request'

export function getLostFoundList(params) {
  return request({ url: '/lost-found', method: 'get', params })
}

export function getLostFoundById(id) {
  return request({ url: `/lost-found/${id}`, method: 'get' })
}

export function createLostFound(data) {
  return request({ url: '/lost-found', method: 'post', data })
}

export function updateLostFoundStatus(id, status) {
  return request({ url: `/lost-found/${id}/status`, method: 'put', params: { status } })
}

export function deleteLostFound(id) {
  return request({ url: `/lost-found/${id}`, method: 'delete' })
}
