import React from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export const ProtectedRoute = ({ children }) => {
  const { user, loading } = useAuth();
  const token = localStorage.getItem('access_token');
  const location = useLocation();

  if (loading) {
    return (
      <div style={{ display: 'flex', height: '100vh', justifyContent: 'center', alignItems: 'center', backgroundColor: '#0B0F19' }}>
        <p style={{ color: '#F3F4F6', fontSize: '1.2rem' }}>Loading Portal Session...</p>
      </div>
    );
  }

  if (!user && !token) {
    return <Navigate to="/login" state={{ from: location }} replace />;
  }

  return children;
};

export const RoleBasedRoute = ({ children, allowedRoles }) => {
  const { role, loading } = useAuth();
  const storedRole = localStorage.getItem('user_role');
  const currentRole = role || storedRole;

  if (loading) {
    return null;
  }

  if (!allowedRoles.includes(currentRole)) {
    return (
      <div style={{ padding: '2rem', display: 'flex', flexDirection: 'column', height: '80vh', justifyContent: 'center', alignItems: 'center' }}>
        <h2 style={{ fontSize: '2rem', color: '#EF4444', marginBottom: '1rem' }}>403 - Access Denied</h2>
        <p style={{ color: '#9CA3AF' }}>You do not have administrative clearance to access this module.</p>
      </div>
    );
  }

  return children;
};
