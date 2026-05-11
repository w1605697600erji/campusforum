import request from '@/utils/request'

export function toggleReplyLike(replyId) {
  return request({ url: `/reply-likes/${replyId}/toggle`, method: 'post' })
}

export function checkReplyLike(replyId) {
  return request({ url: `/reply-likes/${replyId}/check`, method: 'get' })
}
