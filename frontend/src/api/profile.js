import http from './http'

export const myProfile = () => http.get('/profile')
export const updateProfile = (form) => http.put('/profile', form)
export const changePassword = (form) => http.post('/profile/password', form)