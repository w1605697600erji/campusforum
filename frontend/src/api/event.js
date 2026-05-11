import request from '@/utils/request'

export function getEventList(params) {
  return request({ url: '/events', method: 'get', params })
}

export function getEventById(eventId) {
  return request({ url: `/events/${eventId}`, method: 'get' })
}

export function createEvent(data) {
  return request({ url: '/events', method: 'post', data })
}

export function updateEvent(eventId, data) {
  return request({ url: `/events/${eventId}`, method: 'put', data })
}

export function deleteEvent(eventId) {
  return request({ url: `/events/${eventId}`, method: 'delete' })
}

export function registerEvent(eventId) {
  return request({ url: `/events/${eventId}/register`, method: 'post' })
}

export function cancelEventRegistration(eventId) {
  return request({ url: `/events/${eventId}/register`, method: 'delete' })
}

export function checkEventRegistration(eventId) {
  return request({ url: `/events/${eventId}/registration`, method: 'get' })
}

export function getMyRegistrations(params) {
  return request({ url: '/events/registrations/my', method: 'get', params })
}
