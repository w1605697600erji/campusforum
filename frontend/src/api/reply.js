import request from '@/utils/request'

/**
 * 获取帖子的回复列表（扁平结构）
 */
export function getReplies(postId) {
  return request({
    url: `/replies/post/${postId}`,
    method: 'get'
  })
}

/**
 * 获取帖子的回复列表（树形结构）
 */
export function getReplyTree(postId) {
  return request({
    url: `/replies/post/${postId}/tree`,
    method: 'get'
  })
}

/**
 * 创建回复
 */
export function createReply(data) {
  return request({
    url: '/replies',
    method: 'post',
    data
  })
}

/**
 * 删除回复
 */
export function deleteReply(replyId, userName) {
  return request({
    url: `/replies/${replyId}`,
    method: 'delete',
    params: { userName }
  })
}
