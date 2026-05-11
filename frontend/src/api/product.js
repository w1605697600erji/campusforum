import request from '@/utils/request'

export function getProductList(params) {
  return request({ url: '/products', method: 'get', params })
}

export function getProductById(productId) {
  return request({ url: `/products/${productId}`, method: 'get' })
}

export function createProduct(data) {
  return request({ url: '/products', method: 'post', data })
}

export function updateProduct(productId, data) {
  return request({ url: `/products/${productId}`, method: 'put', data })
}

export function deleteProduct(productId) {
  return request({ url: `/products/${productId}`, method: 'delete' })
}

export function getMyProducts(params) {
  return request({ url: '/products/my', method: 'get', params })
}

export function buyProduct(productId) {
  return request({ url: `/products/${productId}/buy`, method: 'post' })
}

export function getMyOrders(params) {
  return request({ url: '/products/orders/my', method: 'get', params })
}
