import React, { createContext, useState, useEffect, useContext } from 'react';
import api from '../services/api';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [role, setRole] = useState(null);
  const [loading, setLoading] = useState(false);
  const [isInitializing, setIsInitializing] = useState(true);

  useEffect(() => {
    // Bootstrap auth state from local storage on reload
    const storedUser = localStorage.getItem('user_profile');
    const storedRole = localStorage.getItem('user_role');
    const token = localStorage.getItem('access_token');

    if (token && storedUser && storedRole) {
      setUser(JSON.parse(storedUser));
      setRole(storedRole);
    }
    setIsInitializing(false);
  }, []);

  const login = async (username, password) => {
    setLoading(true);
    localStorage.removeItem('access_token');
    localStorage.removeItem('refresh_token');
    localStorage.removeItem('user_role');
    localStorage.removeItem('user_profile');
    try {
      const response = await api.post('/auth/login', { username, password });
      const data = response.data.data;
      
      if (data.otpRequired) {
        sessionStorage.setItem('otp_username', username);
        return { success: true, otpRequired: true, username };
      }

      const { accessToken, refreshToken, roles, id, email, username: name } = data;
      const userRole = roles && roles.length > 0 ? roles[0] : null;

      localStorage.setItem('access_token', accessToken);
      localStorage.setItem('refresh_token', refreshToken);
      localStorage.setItem('user_role', userRole);

      const profile = { id, email, username: name };
      localStorage.setItem('user_profile', JSON.stringify(profile));

      setUser(profile);
      setRole(userRole);
      return { success: true, role: userRole };
    } catch (error) {
      const message = error.response?.data?.message || 'Login failed. Please check credentials.';
      return { success: false, error: message };
    } finally {
      setLoading(false);
    }
  };

  const verifyOtp = async (username, otpCode) => {
    setLoading(true);
    try {
      const response = await api.post('/auth/verify-otp', { username, otpCode });
      const { accessToken, refreshToken, roles, id, email, username: name } = response.data.data;
      const userRole = roles && roles.length > 0 ? roles[0] : null;

      localStorage.setItem('access_token', accessToken);
      localStorage.setItem('refresh_token', refreshToken);
      localStorage.setItem('user_role', userRole);

      const profile = { id, email, username: name };
      localStorage.setItem('user_profile', JSON.stringify(profile));

      setUser(profile);
      setRole(userRole);
      return { success: true, role: userRole };
    } catch (error) {
      const message = error.response?.data?.message || 'Verification failed. Please check OTP.';
      return { success: false, error: message };
    } finally {
      setLoading(false);
    }
  };

  const resendOtp = async (username) => {
    try {
      await api.post('/auth/resend-otp', { username });
      return { success: true };
    } catch (error) {
      const message = error.response?.data?.message || 'Failed to resend OTP.';
      return { success: false, error: message };
    }
  };

  const logout = async () => {
    try {
      const refreshToken = localStorage.getItem('refresh_token');
      if (refreshToken) {
        await api.post('/auth/logout', { refreshToken });
      }
    } catch (e) {
      console.error("Logout request error", e);
    } finally {
      localStorage.removeItem('access_token');
      localStorage.removeItem('refresh_token');
      localStorage.removeItem('user_role');
      localStorage.removeItem('user_profile');
      setUser(null);
      setRole(null);
      window.location.href = '/login';
    }
  };

  return (
    <AuthContext.Provider value={{ user, role, loading, login, verifyOtp, resendOtp, logout }}>
      {!isInitializing && children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => useContext(AuthContext);
