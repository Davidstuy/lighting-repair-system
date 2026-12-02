import http from './http'

export const listWorkersAdmin = () => http.get('/admin/workers')
export const workerSkills = () => http.get('/admin/workers/skills')
export const createWorker = (form) => http.post('/admin/workers', form)
export const updateWorkerProfile = (userId, form) => http.put(`/admin/workers/${userId}/profile`, form)
export const setWorkerOnDuty = (userId, onDuty) =>
  http.post(`/admin/workers/${userId}/on-duty?onDuty=${onDuty}`)
export const setWorkerStatus = (userId, status) =>
  http.post(`/admin/workers/${userId}/status?status=${status}`)
