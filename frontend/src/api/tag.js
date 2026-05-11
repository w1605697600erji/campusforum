import request from '@/utils/request'

/**
 * 获取热门标签
 */
export function getPopularTags(limit) {
  return request({
    url: '/tags/popular',
    method: 'get',
    params: { limit }
  })
}

/**
 * 按标签获取帖子
 */
export function getPostsByTag(tagName, params) {
  return request({
    url: `/tags/${tagName}/posts`,
    method: 'get',
    params
  })
}
