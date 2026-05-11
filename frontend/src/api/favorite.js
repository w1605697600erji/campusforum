import request from '@/utils/request'

/**
 * 切换收藏状态
 */
export function toggleFavorite(postId, userName) {
  return request({
    url: `/favorites/post/${postId}`,
    method: 'post',
    params: { userName }
  })
}

/**
 * 检查收藏状态
 */
export function checkFavoriteStatus(postId, userName) {
  return request({
    url: `/favorites/post/${postId}/check`,
    method: 'get',
    params: { userName }
  })
}

/**
 * 获取我的收藏列表
 */
export function getMyFavorites(params) {
  return request({
    url: '/favorites/my',
    method: 'get',
    params
  })
}
