import request from '../utils/request'

export const getOverview = () => request.get('/statistics/overview')
export const getCategory = () => request.get('/statistics/category')
export const getKeywords = () => request.get('/statistics/keywords')
export const getTrend = () => request.get('/statistics/trend')
export const getPlatform = () => request.get('/statistics/platform')
