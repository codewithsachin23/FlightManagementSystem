// components/ProtectedRoute.jsx
import React from 'react';
import { Navigate } from 'react-router-dom';

const ProtectedRoute = ({ children, requiredRole }) => {
  const storedUser = localStorage.getItem('user');
  const user = storedUser ? JSON.parse(storedUser) : null;

  const isLoggedIn = user?.isLoggedIn === true;
  
  if(isLoggedIn){
    return <Navigate to="/home" replace />;
  }
  if (!isLoggedIn) {
    return <Navigate to="/login" replace />;
  }
  if (requiredRole && user.role !== requiredRole) {
    return <Navigate to="/" replace />;
  }

  
  return children;
};

export default ProtectedRoute;