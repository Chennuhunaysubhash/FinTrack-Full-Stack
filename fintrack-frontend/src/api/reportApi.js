import axiosInstance from './axiosInstance';

export const reportApi = {
  pdf: (params) => axiosInstance.get('/api/reports/pdf', {
    params,
    responseType: 'blob',
    headers: { Accept: 'application/pdf' },
  }),
  csv: (params) => axiosInstance.get('/api/reports/csv', {
    params,
    responseType: 'blob',
    headers: { Accept: 'text/plain' },
  }),
  monthly: (params) => axiosInstance.get('/api/reports/monthly', { params }),
  yearly: (params) => axiosInstance.get('/api/reports/yearly', { params }),
  formats: () => axiosInstance.get('/api/reports'),
};