import request from '@/utils/request'

/**
 * 获取 @提及 列表
 */
export function getMentions(params) {
  return request({
    url: '/mentions',
    method: 'get',
    params
  })
}

/**
 * 获取未读 @提及 数量
 */
export function getUnreadMentionCount(userName) {
  return request({
    url: '/mentions/unread-count',
    method: 'get',
    params: { userName }
  })
}

/**
 * 标记 @提及 为已读
 */
export function markMentionAsRead(mentionId) {
  return request({
    url: `/mentions/${mentionId}/read`,
    method: 'put'
  })
}
