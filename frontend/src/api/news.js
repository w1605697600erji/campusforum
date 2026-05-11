import request from '@/utils/request'

export function getNewsList(params) {
  return request({ url: '/news', method: 'get', params })
}

export function getNewsById(newsId) {
  return request({ url: `/news/${newsId}`, method: 'get' })
}

export function createNews(data) {
  return request({ url: '/news', method: 'post', data })
}

export function updateNews(newsId, data) {
  return request({ url: `/news/${newsId}`, method: 'put', data })
}

export function deleteNews(newsId) {
  return request({ url: `/news/${newsId}`, method: 'delete' })
}

export function getAllNews(params) {
  return request({ url: '/news/admin/all', method: 'get', params })
}
