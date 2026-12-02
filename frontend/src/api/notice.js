import http from './http'

export const listNoticesAdmin = (status) =>
  http.get('/admin/notices', { params: { status: status ?? undefined } })
export const createNotice = (form) => http.post('/admin/notices', form)
export const updateNotice = (id, form) => http.put(`/admin/notices/${id}`, form)
export const setNoticeStatus = (id, status) =>
  http.post(`/admin/notices/${id}/status?status=${status}`)
export const deleteNotice = (id) => http.delete(`/admin/notices/${id}`)