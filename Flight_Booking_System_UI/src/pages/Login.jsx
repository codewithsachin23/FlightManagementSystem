import React, { useState } from 'react';
import './Login.css';
import { jwtDecode } from 'jwt-decode';
import { useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import axios from 'axios';
import Navbar from '../components/navbar/navbar';
import { useLoader } from '../utils/LoaderContext';

function Login() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const navigate = useNavigate();
  const { setLoading } = useLoader();

 const handleSubmit = async (e) => {
  e.preventDefault();
  try {
    setLoading(true); // Show loader

    const response = await axios.post('http://localhost:8080/login', {
      email,
      password,
    });

    const {
      access_token,
      refresh_token,
      fullName,
      email: userEmail,
      id,
    } = response.data;

    if (!access_token) {
      toast.error('Login failed: No token returned from server.');
      return;
    }

    const decoded = jwtDecode(access_token);
    const role = decoded.role ? decoded.role.toUpperCase() : '';

    // Store complete user info in localStorage
    const userPayload = {
      isLoggedIn: true,
      token: access_token,
      refreshToken: refresh_token,
      fullName,
      email: userEmail,
      id,
      role,
    };

    localStorage.setItem('user', JSON.stringify(userPayload));

    // Preload profile info into profileExtra for sidebar use
    localStorage.setItem(
      'profileExtra',
      JSON.stringify({ fullName, email: userEmail, role })
    );

    toast.success('Login successful!');

    console.log('User payload:', role, userPayload);
    if (role === 'ADMIN') {
      toast.success('Welcome Admin!');
      navigate('/admin');
    } else {
      toast.success('Welcome Flight Booking System!');
      const pendingFlightId = localStorage.getItem('pendingBookingFlightId');
      if (pendingFlightId) {
        localStorage.removeItem('pendingBookingFlightId');
        navigate(`/search?book=${pendingFlightId}`);
      } else {
        navigate('/');
      }
    }
  } catch (error) {
    toast.error(
      `Login failed: ${error.response ? error.response.data : error.message}`
    );
  } finally {
    setLoading(false); // Hide loader
  }
};
  return (
    <div>
      <Navbar />  
    <div className="auth-container">
      <form className="auth-form" onSubmit={handleSubmit}>
        <h2>Login</h2>
        <input
          type="email"
          placeholder="Email"
          value={email}
          onChange={e => setEmail(e.target.value)}
          required
        />
        <input
          type="password"
          placeholder="Password"
          value={password}
          onChange={e => setPassword(e.target.value)}
          required
        />
        <button type="submit">Login</button>
      </form>
    </div>
    </div>
  );
}

export default Login;