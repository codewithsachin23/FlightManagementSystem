import React, { useState } from 'react';
import './contactSupport.css';
import Navbar from './navbar';

function ContactSupport() {
  const [formData, setFormData] = useState({
    reason: '',
    problem: '',
    email: ''
  });

  const [status, setStatus] = useState('');

  const handleChange = (e) => {
    setFormData(prev => ({
      ...prev,
      [e.target.name]: e.target.value
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setStatus('Submitting...');

    try {
      const response = await fetch('/help', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(formData)
      });

      if (response.ok) {
        setStatus('✅ Message sent successfully!');
        setFormData({ reason: '', problem: '', email: '' });
      } else {
        setStatus('⚠️ Failed to submit. Please try again.');
      }
    } catch (error) {
      console.error('Error:', error);
      setStatus('⚠️ Server error. Try again later.');
    }
  };

  return (
    <>
    <Navbar />
    <div className="contact-support-container">
      <h1>📬 Contact Support</h1>
      <form onSubmit={handleSubmit} className="contact-form">
        <label>
          Reason for Contact:
          <select name="reason" value={formData.reason} onChange={handleChange} required>
            <option value="">--Select a Reason--</option>
            <option value="booking">Booking Issue</option>
            <option value="checkin">Check-in Problem</option>
            <option value="login">Login Trouble</option>
            <option value="other">Other</option>
          </select>
        </label>

        <label>
          Describe Your Problem:
          <textarea
            name="problem"
            value={formData.problem}
            onChange={handleChange}
            placeholder="Explain the issue in detail..."
            required
          />
        </label>

        <label>
          Your Email:
          <input
            type="email"
            name="email"
            value={formData.email}
            onChange={handleChange}
            placeholder="you@example.com"
            required
          />
        </label>

        <button type="submit">Send Message</button>
        <p className="form-status">{status}</p>
      </form>
    </div>
    </>
  );
}

export default ContactSupport;