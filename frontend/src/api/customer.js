import http from './http'

export const listCustomersAdmin = (keyword) =>
  http.get('/admin/customers', { params: { keyword: keyword || undefined } })
export const customerDetail = (userId) => http.get(`/admin/customers/${userId}`)
export const setCustomerStatus = (userId, status) =>
  http.post(`/admin/customers/${userId}/status?status=${status}`)