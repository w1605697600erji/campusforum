import request from '@/utils/request'

export function checkin() {
  return request({ url: '/points/checkin', method: 'post' })
}

export function getCheckinStatus() {
  return request({ url: '/points/status', method: 'get' })
}
