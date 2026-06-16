import React from 'react';
import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Home from './pages/home/home';
import Login from './pages/Login';
import Signup from './pages/Signup';
import Admin from './pages/AdminDashboard';
import AllFlights from './components/AllFlights';
import Search from './components/Search';
import { ToastContainer } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';
import ProtectedRoute from './components/ProtectedRoute';
import BookFlightForm from './components/BookFlightForm';
import SuccessPage from './pages/SuccessPage';
import UserBookings from './components/UserBookings';
import { LoaderProvider, useLoader } from './utils/LoaderContext.jsx';
import Loader from './components/Loader';
import CheckIn from './components/CheckIn';
import './App.css'; 
import HelpSupport from './components/navbar/HelpSupport.jsx';
import ContactSupport from './components/navbar/ContactSupport.jsx';
import Profile from './components/Peofile.jsx';
import PublicRoute from './components/publicRoute.jsx';

function AppContent() {
  const { loading } = useLoader();
  

  return (
    <>
      {loading && <Loader />}
      <ToastContainer position="top-right" autoClose={3000} />
      <Router>
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/home" element={<Home />} />
          <Route path="/flights" element={<AllFlights />} />
          <Route path="/contact" element={<HelpSupport />} />
          <Route path="/contactpage" element={<ContactSupport />} />


<Route
  path="/login"
  element={
    <PublicRoute>
      <Login />
    </PublicRoute>
  }
/>

<Route
  path="/signup"
  element={
    <PublicRoute>
      <Signup />
    </PublicRoute>
  }
/>
          <Route
            path="/admin/*"
            element={
              <ProtectedRoute requiredRole="ADMIN">
                <Admin />
              </ProtectedRoute>
            }
          />
          <Route path="/search" element={<Home />} />
          <Route path="/searchResult" element={<Home />} />
          <Route path="/booking/:flightId" element={<Home />} />
          <Route path="/booking-success" element={<SuccessPage />} />
          <Route path="/bookings" element={<UserBookings />} />
          <Route path="/checkin" element={<CheckIn />} />
          <Route path="/profile" element={<Profile />} />
        </Routes>
      </Router>
    </>
  );
}

function App() {
  return (
    <LoaderProvider>
      <AppContent />
    </LoaderProvider>
  );
}

export default App;