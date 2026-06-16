// components/PublicRoute.jsx
import React from 'react';
import { Navigate } from 'react-router-dom';

const PublicRoute = ({ children }) => {
  const user = JSON.parse(localStorage.getItem('user'));
  const isLoggedIn = user?.isLoggedIn === true;

  return isLoggedIn ? <Navigate to="/home" replace /> : children;
};

export default PublicRoute;