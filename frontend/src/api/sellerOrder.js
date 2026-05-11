import request from '@/utils/request'

export function getMySellerOrders(params) {
  return request({ url: '/products/orders/seller', method: 'get', params })
}

export function payOrder(orderId) {
  return request({ url: `/products/orders/${orderId}/pay`, method: 'put' })
}

export function confirmOrder(orderId) {
  return request({ url: `/products/orders/${orderId}/confirm`, method: 'put' })
}

export function cancelOrder(orderId) {
  return request({ url: `/products/orders/${orderId}/cancel`, method: 'put' })
}
