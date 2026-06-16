// src/utils/logout.js
import axios from 'axios';
import { toast } from 'react-toastify';

export const logout = async (navigate) => {
  const user = JSON.parse(localStorage.getItem('user'));
  const token = user?.token;

  try {
    if (token) {
      await axios.post('http://localhost:8080/logout', {}, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });
    }
    toast.success('Logged out successfully!');
  } catch (error) {
    toast.error(`Logout failed: ${error.response?.data || error.message}`);
  } finally {
    localStorage.removeItem('user');
    navigate('/login');
  }
};