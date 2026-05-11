import request from '@/utils/request'

/**
 * 获取所有用户列表
 */
export function getAllUsers() {
  return request({
    url: '/admin/users',
    method: 'get'
  })
}

/**
 * 禁用/启用用户
 */
export function updateUserStatus(userName, status) {
  return request({
    url: `/admin/users/${userName}/status`,
    method: 'put',
    params: { status }
  })
}

/**
 * 删除用户
 */
export function deleteUser(userName) {
  return request({
    url: `/admin/users/${userName}`,
    method: 'delete'
  })
}

/**
 * 获取所有帖子列表
 */
export function getAllPosts(params) {
  return request({
    url: '/admin/posts',
    method: 'get',
    params
  })
}

/**
 * 管理员删除帖子
 */
export function adminDeletePost(postId) {
  return request({
    url: `/admin/posts/${postId}`,
    method: 'delete'
  })
}

/**
 * 管理员删除回复
 */
export function adminDeleteReply(replyId) {
  return request({
    url: `/admin/replies/${replyId}`,
    method: 'delete'
  })
}

/**
 * 获取论坛统计数据
 */
export function getStats() {
  return request({
    url: '/admin/stats',
    method: 'get'
  })
}

/**
 * 获取活跃用户
 */
export function getActiveUsers() {
  return request({
    url: '/admin/active-users',
    method: 'get'
  })
}
