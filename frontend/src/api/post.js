import request from '@/utils/request'

/**
 * 获取帖子列表
 */
export function getPostList(params) {
  return request({
    url: '/posts',
    method: 'get',
    params
  })
}

/**
 * 获取帖子详情
 */
export function getPostById(postId) {
  return request({
    url: `/posts/${postId}`,
    method: 'get'
  })
}

/**
 * 创建帖子
 */
export function createPost(data) {
  return request({
    url: '/posts',
    method: 'post',
    data
  })
}

/**
 * 删除帖子
 */
export function deletePost(postId, userName, userRole) {
  return request({
    url: `/posts/${postId}`,
    method: 'delete',
    params: { userName, userRole }
  })
}

/**
 * 搜索帖子
 */
export function searchPosts(params) {
  return request({
    url: '/posts/search',
    method: 'get',
    params
  })
}

/**
 * 获取当前用户的帖子
 */
export function getMyPosts(params) {
  return request({
    url: '/posts/my',
    method: 'get',
    params
  })
}

/**
 * 获取指定用户的帖子
 */
export function getUserPosts(userName, params) {
  return request({
    url: `/posts/user/${userName}`,
    method: 'get',
    params
  })
}

/**
 * 更新帖子
 */
export function updatePost(postId, data) {
  return request({
    url: `/posts/${postId}`,
    method: 'put',
    data
  })
}

/**
 * 获取热门帖子
 */
export function getHotPosts(limit = 5) {
  return request({
    url: '/posts/hot',
    method: 'get',
    params: { limit }
  })
}
