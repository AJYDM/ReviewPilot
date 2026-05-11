import request from '../utils/request'

export const saveTemplate = (data) => request.post('/templates', data)
export const pageTemplates = (params) => request.get('/templates/page', { params })
export const updateTemplate = (id, data) => request.put(`/templates/${id}`, data)
export const deleteTemplate = (id) => request.delete(`/templates/${id}`)
export const useTemplate = (id) => request.post(`/templates/${id}/use`)
