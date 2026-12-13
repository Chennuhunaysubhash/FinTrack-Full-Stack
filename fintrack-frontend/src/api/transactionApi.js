import api from './axiosInstance';

export const transactionApi = {
  list: (params) => api.get('/api/transactions', { params }),
  create: (data) => api.post('/api/transactions', data),
  getById: (id) => api.get(`/api/transactions/${id}`),
  update: (id, data) => api.put(`/api/transactions/${id}`, data),
  delete: (id) => api.delete(`/api/transactions/${id}`),
  search: (keyword, params) =>
    api.get('/api/transactions/search', { params: { q: keyword, ...params } }),
  filter: (params) => api.get('/api/transactions/filter', { params }),
};