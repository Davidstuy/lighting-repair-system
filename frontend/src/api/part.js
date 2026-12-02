import http from './http'

export const listParts = () => http.get('/parts')
export const lowStockParts = () => http.get('/parts/low-stock')
export const stockIn = (id, qty, remark) =>
  http.post(`/parts/${id}/stock-in`, { qty, remark })
export const adjustStock = (id, stock, remark) =>
  http.post(`/parts/${id}/adjust`, { stock, remark })
export const stockRecords = (id) => http.get(`/parts/${id}/records`)

export const createPartRequest = (orderId, partId, qty) =>
  http.post('/part-requests', { orderId, partId, qty })
export const myPartRequests = () => http.get('/part-requests/mine')
export const listPartRequests = (status) =>
  http.get('/part-requests', { params: { status } })
export const approvePartRequest = (id) => http.post(`/part-requests/${id}/approve`)
export const rejectPartRequest = (id, remark) =>
  http.post(`/part-requests/${id}/reject?remark=${encodeURIComponent(remark || '')}`)
