import React, { useState, useEffect, useRef } from 'react';
import './navbar.css';
import { useNavigate } from 'react-router-dom';
import { logout } from '../../utils/logout';
 import Swal from 'sweetalert2';
function Navbar() {
  const navigate = useNavigate();
  const [active, setActive] = useState('Home');
  const [user, setUser] = useState(null);
  const [userprofile, setUserprofile] = useState(null);
  const [showProfileSidebar, setShowProfileSidebar] = useState(false);
  const sidebarRef = useRef(null);

  const navLinks = [
    { name: 'Home', path: '/' },
    { name: 'All Flights', path: '/flights' },
    { name: 'Help & Support', path: '/contact' },
  ];

  useEffect(() => {
    const storedUser = JSON.parse(localStorage.getItem('user'));
    setUser(storedUser);

    const profile = JSON.parse(localStorage.getItem('profileExtra'));
    setUserprofile(profile);
  }, []);

  // Close sidebar when clicking outside
  useEffect(() => {
    const handleClickOutside = (event) => {
      if (sidebarRef.current && !sidebarRef.current.contains(event.target)) {
        setShowProfileSidebar(false);
      }
    };

    if (showProfileSidebar) {
      document.addEventListener('mousedown', handleClickOutside);
    }

    return () => {
      document.removeEventListener('mousedown', handleClickOutside);
    };
  }, [showProfileSidebar]);

  const handleNav = (name, path) => {
    setActive(name);
    navigate(path);
  };

 

const handleLogout = async () => {
  const result = await Swal.fire({
    title: 'Are you sure?',
    text: 'You will be logged out of your account.',
    icon: 'warning',
    showCancelButton: true,
    confirmButtonColor: '#3085d6',
    cancelButtonColor: '#d33',
    confirmButtonText: 'Yes, logout',
  });
  if (result.isConfirmed) {

    localStorage.removeItem('user');          
   

    
    await logout(navigate);                 
    setUser(null);
    setShowProfileSidebar(false);

    Swal.fire({
      title: 'Logged out!',
      text: 'You have been successfully logged out.',
      icon: 'success',
      timer: 2000,
      showConfirmButton: false,
    });
  }
};

  // Refresh profile info when sidebar is toggled
  const handleToggleSidebar = () => {
    const latestProfile = JSON.parse(localStorage.getItem('profileExtra'));
    setUserprofile(latestProfile);
    setShowProfileSidebar((prev) => !prev);
  };

  return (
    <>
      <nav className="navbar modern-navbar">
        <div
          className="navbar-logo"
          onClick={() => handleNav('Home', '/')}
          style={{ cursor: 'pointer' }}
        >
          <span className="navbar-brand">FBA</span>
          <span className="navbar-sub">Flight Booking Agency</span>
        </div>

        <ul className="navbar-links">
          {navLinks.map((link) => (
            <li key={link.name}>
              <button className="nav-link-btn" onClick={() => handleNav(link.name, link.path)}>
                {link.name}
                <span className="nav-underline"></span>
              </button>
            </li>
          ))}
        </ul>
<div className="navbar-actions">
  {user?.isLoggedIn ? (
    <div className="profile-container">
      <div className="profile-icon" onClick={handleToggleSidebar}>
        👤
      </div>
      <span className="profile-namee" onClick={handleToggleSidebar}>
        Hey, {user.role === 'ADMIN' ? 'Admin' : userprofile?.fullName?.split(' ')[0] || 'User'}
      </span>
    </div>
  ) : (
    <>
      <button className="navbar-contact-btn login" onClick={() => navigate('/login')}>
        Login
      </button>
      <button className="navbar-contact-btn signup" onClick={() => navigate('/signup')}>
        Sign Up
      </button>
    </>
  )}
</div>
      </nav>

      {showProfileSidebar && <div className="sidebar-overlay"></div>}

      {showProfileSidebar && (
        <div ref={sidebarRef} className="profile-sidebar slide-in">
          <button className="close-btn" onClick={() => setShowProfileSidebar(false)}>
            ×
          </button>
          <div className="profile-sidebar-header">
            <div className="profile-avatar">
              <img
                src="https://cdn-icons-png.flaticon.com/128/64/64572.png"
                className="profile-i"
                alt=""
              />
            </div>
            <span className="profile-name">{userprofile?.fullName || 'User Profile'}</span>
          </div>

          <ul className="profile-options">
            <li
              onClick={() => {
                navigate('/profile');
                setShowProfileSidebar(false);
              }}
            >
              <img
                src="https://cdn-icons-png.flaticon.com/128/3135/3135715.png"
                className="profile-i"
                alt=""
              />
              My profile
            </li>
              {/* Only show bookings and check-in if not ADMIN */}
  {user?.role !== 'ADMIN' && (
    <>
      <li
        onClick={() => {
          navigate('/bookings');
          setShowProfileSidebar(false);
        }}
      >
        <img
          src="https://cdn-icons-png.flaticon.com/128/5110/5110934.png"
          className="profile-i"
          alt=""
        />
        My Bookings
      </li>
      <li
        onClick={() => {
          navigate('/checkin');
          setShowProfileSidebar(false);
        }}
      >
        <img
          src="https://cdn-icons-png.flaticon.com/128/9576/9576047.png"
          className="profile-i"
          alt=""
        />
        Check-In
      </li>
           </>
           )}
          </ul>
          <button className="sidebar-logout-btn" onClick={handleLogout}>
            🚪 Logout
          </button>
        </div>
      )}
    </>
  );
}

export default Navbar;