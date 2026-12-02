import http from './http'

export const listOrders = () => http.get('/orders')
export const orderLogs = (id) => http.get(`/orders/${id}/logs`)
export const recommendOrders = (id) => http.get(`/dispatch/recommend/${id}`)
export const assignOrder = (orderId, workerId) =>
  http.post(`/dispatch/assign?orderId=${orderId}&workerId=${workerId}`)
export const listWorkers = () => http.get('/dispatch/workers')
export const cancelOrder = (orderId, reason) =>
  http.post(`/orders/${orderId}/cancel?reason=${encodeURIComponent(reason)}`)
