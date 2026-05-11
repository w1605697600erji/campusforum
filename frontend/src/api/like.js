import request from '@/utils/request'

/**
 * 切换点赞状态（点赞/取消点赞）
 */
export function toggleLike(postId, userName) {
  return request({
    url: `/likes/post/${postId}`,
    method: 'post',
    params: { userName }
  })
}

/**
 * 检查点赞状态
 */
export function checkLikeStatus(postId, userName) {
  return request({
    url: `/likes/post/${postId}/check`,
    method: 'get',
    params: { userName }
  })
}
