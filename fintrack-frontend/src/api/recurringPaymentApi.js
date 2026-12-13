import api from './axiosInstance';

export const recurringPaymentApi = {
  list: (params) => api.get('/api/recurring-payments', { params }),
  create: (data) => api.post('/api/recurring-payments', data),
  getById: (id) => api.get(`/api/recurring-payments/${id}`),
  update: (id, data) => api.put(`/api/recurring-payments/${id}`, data),
  delete: (id) => api.delete(`/api/recurring-payments/${id}`),
  pause: (id) => api.post(`/api/recurring-payments/${id}/pause`),
  resume: (id) => api.post(`/api/recurring-payments/${id}/resume`),
};