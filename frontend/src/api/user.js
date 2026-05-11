import request from '@/utils/request'

/**
 * 获取用户资料
 */
export function getUserProfile(userName) {
  return request({
    url: `/user/profile/${userName}`,
    method: 'get'
  })
}

/**
 * 获取用户统计
 */
export function getUserStats(userName) {
  return request({
    url: `/user/stats/${userName}`,
    method: 'get'
  })
}

/**
 * 更新用户资料
 */
export function updateUserProfile(data) {
  return request({
    url: '/user/profile',
    method: 'put',
    data
  })
}

/**
 * 修改密码
 */
export function changePassword(data) {
  return request({
    url: '/user/password',
    method: 'put',
    data
  })
}
