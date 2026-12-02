import http from './http'

export const myAddresses = () => http.get('/addresses')
export const createAddress = (form) => http.post('/addresses', form)
export const updateAddress = (id, form) => http.put(`/addresses/${id}`, form)
export const setDefaultAddress = (id) => http.post(`/addresses/${id}/default`)
export const deleteAddress = (id) => http.delete(`/addresses/${id}`)