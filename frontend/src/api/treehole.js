import request from '@/utils/request'

export function getTreeHoleList(params) {
  return request({
    url: '/treehole',
    method: 'get',
    params
  })
}

export function getTreeHolePost(id) {
  return request({
    url: `/treehole/${id}`,
    method: 'get'
  })
}

export function createTreeHolePost(data) {
  return request({
    url: '/treehole',
    method: 'post',
    data
  })
}

export function deleteTreeHolePost(id) {
  return request({
    url: `/treehole/${id}`,
    method: 'delete'
  })
}

export function getTreeHoleReplies(treeHoleId) {
  return request({
    url: `/treehole/${treeHoleId}/replies`,
    method: 'get'
  })
}

export function createTreeHoleReply(treeHoleId, data) {
  return request({
    url: `/treehole/${treeHoleId}/replies`,
    method: 'post',
    data
  })
}

export function deleteTreeHoleReply(replyId) {
  return request({
    url: `/treehole/replies/${replyId}`,
    method: 'delete'
  })
}
