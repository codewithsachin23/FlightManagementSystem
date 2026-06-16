import React from 'react';
import './helpSupport.css';
import { useNavigate } from 'react-router-dom';
import Navbar from './navbar.jsx';
function HelpSupport() {
  const navigate = useNavigate();

  return (

    <>
    <Navbar />
    <div className="help-container">
      <h1> Help & Support</h1>
      <p>If you're facing issues or have any questions, we're here to help! Below are some frequently asked topics:</p>

      <section className="help-section">
        <h3>📄 How to View Bookings</h3>
        <p>Go to your profile sidebar and click "View Bookings" to see your upcoming flights and manage them easily.</p>
      </section>

      <section className="help-section">
        <h3>🛫 Check-In Assistance</h3>
        <p>Click the "Check-In" option in your profile to begin the process. Make sure to check-in 24 hours before departure.</p>
      </section>

      <section className="help-section">
        <h3>🔐 Login & Account Issues</h3>
        <p>If you're having trouble signing in, create a new account from the Sign-Up page.</p>
      </section>

      <section className="help-section">
        <h3>🧑‍💼 Need More Help?</h3>
        <p>Contact our support team via the <button className="link-btn" onClick={() => navigate('/contactpage')}>Contact Page</button>. We're available 24/7 to assist you.</p>
      </section>
    </div>
    </>

  );
}

export default HelpSupport;