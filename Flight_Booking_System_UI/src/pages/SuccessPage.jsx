import React, { useEffect, useState, useRef } from 'react';
import { useLocation } from 'react-router-dom';
import './SuccessPage.css';
import { useLoader } from '../utils/LoaderContext';

function SuccessPage() {
  const [details, setDetails] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const location = useLocation();
  const hasFetched = useRef(false); // ✅ Prevent duplicate fetch

  const params = new URLSearchParams(location.search);
  const referenceIds = params.get('referenceIds');
  const { setLoading: setGlobalLoading } = useLoader();

  useEffect(() => {
    if (hasFetched.current || !referenceIds || referenceIds.trim() === '') return;

    hasFetched.current = true; // ✅ Mark as fetched

    setGlobalLoading(true); // Show global loader
    fetch(`http://localhost:8080/bookings/success?referenceIds=${referenceIds}`)
      .then(res => res.json())
      .then(data => {
        if (!Array.isArray(data) || data.length === 0) {
          setError('No booking details found.');
        } else {
          setDetails(data);
        }
        setLoading(false);
      })
      .catch(() => {
        setError('Failed to confirm payment.');
        setLoading(false);
      })
      .finally(() => {
        setGlobalLoading(false); // Hide global loader
      });
  }, [referenceIds]);

  if (loading) {
    return (
      <div className="success-page">
        <div className="loader"></div>
        Loading booking confirmation...
      </div>
    );
  }

  if (error) {
    return (
      <div className="success-page">
        <div className="error">{error}</div>
      </div>
    );
  }

  const flightInfo = details[0];
  const totalAmount = details.reduce((sum, req) => sum + (req.totalAmountPaid || 0), 0);

 return (
  <div className="ticket-container">
    <div className="ticket-header">
      <h2>✈️ E-Ticket Confirmation</h2>
      <p className="ticket-status confirmed">{flightInfo.status}</p>
    </div>

    <div className="ticket-body">
      <div className="flight-info">
        <div className="route">
          <span className="airport">{flightInfo.departureAirport}</span>
          <span className="arrow">→</span>
          <span className="airport">{flightInfo.arrivalAirport}</span>
        </div>
        <div className="flight-meta">
          <p><strong>Flight:</strong> {flightInfo.flightName} ({flightInfo.flightId})</p>
          <p><strong>Departure:</strong> {flightInfo.departureTime?.replace('T', ' ')}</p>
          <p><strong>Arrival:</strong> {flightInfo.arrivalTime?.replace('T', ' ')}</p>
        </div>
      </div>

      <div className="passenger-section">
        <h3>👤 Passenger Details</h3>
        <ul className="passenger-list">
          {details.map((req, idx) => (
            <li key={idx}>
              <strong>{req.passengerName}</strong> — Seat: {req.seatNumber}, Booking ID: {req.bookingId}
            </li>
          ))}
        </ul>
      </div>

      <div className="ticket-footer">
        <p><strong>Total Paid:</strong> ₹{totalAmount.toFixed(2)}</p>
        <a href="/" className="home-btn">🏠 Back to Home</a>
      </div>
    </div>
  </div>
)}

export default SuccessPage;