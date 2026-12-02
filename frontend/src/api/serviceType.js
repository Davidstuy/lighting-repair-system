import http from './http'

export const listServiceTypesAdmin = () => http.get('/admin/service-types')
export const createServiceType = (form) => http.post('/admin/service-types', form)
export const updateServiceType = (id, form) => http.put(`/admin/service-types/${id}`, form)
export const setServiceTypeStatus = (id, status) =>
  http.post(`/admin/service-types/${id}/status?status=${status}`)
export const deleteServiceType = (id) => http.delete(`/admin/service-types/${id}`)