import http from './http'

export const myWorkerProfile = () => http.get('/worker/profile')
export const setMyOnDuty = (onDuty) => http.post(`/worker/on-duty?onDuty=${onDuty}`)
export const myPerformance = () => http.get('/worker/performance')