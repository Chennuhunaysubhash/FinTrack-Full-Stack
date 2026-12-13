import api from './axiosInstance';

export const authApi = {
  register: (data) => api.post('/api/auth/register', data),
  login: (data) => api.post('/api/auth/login', data),
  refresh: (data) => api.post('/api/auth/refresh', data),
  logout: (data) => api.post('/api/auth/logout', data),
};

export const refreshAccessToken = async () => {
  const response = await authApi.refresh({});
  return response.data.data;
};