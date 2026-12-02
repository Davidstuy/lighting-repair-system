import http from './http'

export const serviceTypes = () => http.get('/catalog/service-types')
export const publicNotices = () => http.get('/notices/public')
export const createOrder = (form) => http.post('/orders', form)
export const myOrders = () => http.post('/orders/mine')
export const orderPool = () => http.get('/orders/pool')
export const orderLogs = (id) => http.get(`/orders/${id}/logs`)
export const acceptOrder = (id) => http.post(`/orders/${id}/accept`)
export const rejectOrder = (id) => http.post(`/orders/${id}/reject`)
export const checkinOrder = (id) => http.post(`/orders/${id}/checkin`)
export const quoteOrder = (id, form) => http.post(`/orders/${id}/quote`, form)
export const confirmOrder = (id) => http.post(`/orders/${id}/confirm`)
export const reworkOrder = (id, reason) =>
  http.post(`/orders/${id}/rework?reason=${encodeURIComponent(reason || '')}`)
export const cancelOrder = (id, reason) =>
  http.post(`/orders/${id}/cancel?reason=${encodeURIComponent(reason)}`)
export const submitEvaluation = (form) => http.post('/evaluations', form)
export const myEvaluations = () => http.get('/evaluations/mine')
