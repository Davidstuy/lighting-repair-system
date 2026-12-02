import http from './http'

export const dashboardStats = () => http.get('/stats/dashboard')
