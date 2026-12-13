import axiosInstance from './axiosInstance';

export const fileApi = {
  upload: (file, transactionId) => {
    const formData = new FormData();
    formData.append('file', file);
    if (transactionId) formData.append('transactionId', transactionId);
    return axiosInstance.post('/api/files/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
  download: (fileId) => axiosInstance.get(`/api/files/${fileId}`, { responseType: 'blob' }),
  delete: (fileId) => axiosInstance.delete(`/api/files/${fileId}`),
  list: (params) => axiosInstance.get('/api/files', { params }),
  listByTransaction: (transactionId, params) => axiosInstance.get(`/api/files/transaction/${transactionId}`, { params }),
};