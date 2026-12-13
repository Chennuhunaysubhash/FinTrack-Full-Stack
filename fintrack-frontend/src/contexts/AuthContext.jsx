import { createContext, useContext, useState, useEffect } from 'react';
import { authApi } from '../api/authApi';
import api from '../api/axiosInstance';
import {
  getAccessToken,
  setAccessToken,
  setRefreshToken,
  removeTokens,
} from '../services/tokenService';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const initialToken = getAccessToken();
  const [user, setUser] = useState(null);
  const [isLoading, setIsLoading] = useState(!!initialToken);
  const [error, setError] = useState(null);

  // Validate token on app init
  useEffect(() => {
    const validateToken = async () => {
      if (!initialToken) {
        setIsLoading(false);
        return;
      }
      try {
        const response = await api.get('/api/users/me');
        setUser({ email: response.data.data.email, name: response.data.data.name });
      } catch {
        removeTokens();
        setUser(null);
      } finally {
        setIsLoading(false);
      }
    };
    validateToken();
  }, [initialToken]);

  const login = async (email, password) => {
    try {
      setIsLoading(true);
      setError(null);
      const response = await authApi.login({ email, password });
      const { accessToken, refreshToken } = response.data.data;
      setAccessToken(accessToken);
      setRefreshToken(refreshToken);
      setUser({ email });
      setIsLoading(false);
      return { success: true };
    } catch (err) {
      const message = err.response?.data?.message || 'Login failed';
      setError(message);
      setIsLoading(false);
      return { success: false, error: message };
    }
  };

  const register = async (data) => {
    try {
      setIsLoading(true);
      setError(null);
      const response = await authApi.register(data);
      setIsLoading(false);
      return { success: true, data: response.data.data };
    } catch (err) {
      const message = err.response?.data?.message || 'Registration failed';
      setError(message);
      setIsLoading(false);
      return { success: false, error: message };
    }
  };

  const logout = async () => {
    try {
      await authApi.logout({});
    } catch {
      // Ignore logout errors
    }
    removeTokens();
    setUser(null);
    setError(null);
    window.location.href = '/login';
  };

  const refreshToken = async () => {
    try {
      const response = await authApi.refresh({});
      const { accessToken, refreshToken } = response.data.data;
      setAccessToken(accessToken);
      setRefreshToken(refreshToken);
      return { success: true };
    } catch {
      removeTokens();
      setUser(null);
      window.location.href = '/login';
      return { success: false };
    }
  };

  const value = {
    user,
    token: getAccessToken(),
    isAuthenticated: !!getAccessToken(),
    isLoading,
    error,
    login,
    register,
    logout,
    refreshToken,
  };

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider');
  }
  return context;
};