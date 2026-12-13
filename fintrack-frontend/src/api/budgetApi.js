import api from './axiosInstance';

export const budgetApi = {
  list: (params) => api.get('/api/budgets', { params }),
  create: (data) => api.post('/api/budgets', data),
  getById: (id) => api.get(`/api/budgets/${id}`),
  update: (id, data) => api.put(`/api/budgets/${id}`, data),
  delete: (id) => api.delete(`/api/budgets/${id}`),
  summary: () => api.get('/api/budgets/summary'),
  alerts: () => api.get('/api/budgets/alerts'),
};