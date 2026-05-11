import request from '@/utils/request'

// 登录
export function login(data) {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

// 注册
export function register(data) {
  return request({
    url: '/auth/register',
    method: 'post',
    data
  })
}

// 退出
export function logout() {
  return request({
    url: '/auth/logout',
    method: 'post'
  })
}

// 检查用户名是否存在
export function checkUsername(userName) {
  return request({
    url: '/auth/check-username',
    method: 'get',
    params: { userName }
  })
}
