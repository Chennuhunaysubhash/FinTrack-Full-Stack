import axiosInstance from './axiosInstance';

export const dashboardApi = {
  summary: (params) => axiosInstance.get('/api/dashboard/summary', { params }),
  monthly: (params) => axiosInstance.get('/api/dashboard/monthly', { params }),
  categoryWise: (params) => axiosInstance.get('/api/dashboard/category-wise', { params }),
  budgetUtilization: (params) => axiosInstance.get('/api/dashboard/budget-utilization', { params }),
  recentTransactions: (params) => axiosInstance.get('/api/dashboard/recent-transactions', { params }),
};