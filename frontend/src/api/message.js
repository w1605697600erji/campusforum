import request from '@/utils/request'

/**
 * 获取会话列表
 */
export function getConversations() {
  return request({
    url: '/messages/conversations',
    method: 'get'
  })
}

/**
 * 获取与指定用户的聊天记录
 */
export function getConversation(userName, params) {
  return request({
    url: `/messages/conversation/${userName}`,
    method: 'get',
    params
  })
}

/**
 * 发送私信
 */
export function sendMessage(data) {
  return request({
    url: '/messages',
    method: 'post',
    data
  })
}

/**
 * 标记消息为已读
 */
export function markAsRead(senderName) {
  return request({
    url: `/messages/${senderName}/read`,
    method: 'put'
  })
}

/**
 * 获取未读私信数
 */
export function getUnreadCount() {
  return request({
    url: '/messages/unread-count',
    method: 'get'
  })
}
