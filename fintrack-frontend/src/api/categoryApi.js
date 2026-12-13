import api from './axiosInstance';

export const categoryApi = {
  list: (params) => api.get('/api/categories', { params }),
  create: (data) => api.post('/api/categories', data),
  getById: (id) => api.get(`/api/categories/${id}`),
  update: (id, data) => api.put(`/api/categories/${id}`, data),
  delete: (id) => api.delete(`/api/categories/${id}`),
};