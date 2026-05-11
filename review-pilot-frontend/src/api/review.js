import request from '../utils/request'

export const createReview = (data) => request.post('/reviews', data)
export const pageReviews = (params) => request.get('/reviews/page', { params })
export const getReview = (id) => request.get(`/reviews/${id}`)
export const updateReviewStatus = (id, status) => request.put(`/reviews/${id}/status`, { status })
export const deleteReview = (id) => request.delete(`/reviews/${id}`)
