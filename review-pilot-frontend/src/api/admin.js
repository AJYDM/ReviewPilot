import request from '../utils/request'

export const getAdminOverview = () => request.get('/admin/overview')
export const pageAdminUsers = (params) => request.get('/admin/users/page', { params })
export const updateAdminUser = (id, data) => request.put(`/admin/users/${id}`, data)
export const pageAdminReviews = (params) => request.get('/admin/reviews/page', { params })
export const updateAdminReviewStatus = (id, status) => request.put(`/admin/reviews/${id}/status`, { status })
export const getAdminCategory = () => request.get('/admin/statistics/category')
export const getAdminPlatform = () => request.get('/admin/statistics/platform')
export const getAdminTrend = () => request.get('/admin/statistics/trend')
