import request from '../utils/request'

export const analyzeText = (reviewContent) => request.post('/ai/analyze', { reviewContent })
export const generateReply = (data) => request.post('/ai/reply', data)
export const generateAllReplies = (data) => request.post('/ai/reply/all-styles', data)
export const listReplies = (reviewId) => request.get(`/ai/replies/${reviewId}`)
