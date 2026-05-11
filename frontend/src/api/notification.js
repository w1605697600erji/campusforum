import request from '@/utils/request'

/**
 * 获取通知列表
 */
export function getNotifications(params) {
  return request({
    url: '/notifications',
    method: 'get',
    params
  })
}

/**
 * 获取未读通知数
 */
export function getUnreadCount(userName) {
  return request({
    url: '/notifications/unread-count',
    method: 'get',
    params: { userName }
  })
}

/**
 * 标记通知为已读
 */
export function markAsRead(notificationId) {
  return request({
    url: `/notifications/${notificationId}/read`,
    method: 'put'
  })
}

/**
 * 标记所有通知为已读
 */
export function markAllAsRead(userName) {
  return request({
    url: '/notifications/read-all',
    method: 'put',
    params: { userName }
  })
}
