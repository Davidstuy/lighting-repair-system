import http from './http'

export const listCategories = () => http.get('/admin/product-categories')
export const createCategory = (form) => http.post('/admin/product-categories', form)
export const updateCategory = (id, form) => http.put(`/admin/product-categories/${id}`, form)
export const deleteCategory = (id) => http.delete(`/admin/product-categories/${id}`)

export const listProducts = (params) => http.get('/admin/products', { params })
export const createProduct = (form) => http.post('/admin/products', form)
export const updateProduct = (id, form) => http.put(`/admin/products/${id}`, form)
export const setProductStatus = (id, status) =>
  http.post(`/admin/products/${id}/status?status=${status}`)
export const deleteProduct = (id) => http.delete(`/admin/products/${id}`)