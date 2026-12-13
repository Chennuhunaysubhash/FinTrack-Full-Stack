import api from './axiosInstance';

export const currencyApi = {
  list: () => api.get('/api/currency/currencies'),
  rates: (params) => api.get('/api/currency/rates', { params }),
  convert: (data) => api.post('/api/currency/convert', data),
};