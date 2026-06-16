import React, { useEffect, useState } from 'react';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';
import './SearchResults.css';
import { useLoader } from '../utils/LoaderContext';

function SearchResults({ from, to, date, onBack }) {
  const [flights, setFlights] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const navigate = useNavigate();
  const { setLoading: setGlobalLoading } = useLoader();

  useEffect(() => {
    const fetchFlights = async () => {
      setLoading(true);
      setGlobalLoading(true); // Show global loader
      setError('');
      try {
        const res = await axios.get(
          `http://localhost:8080/flights/search?departure=${encodeURIComponent(from)}&destination=${encodeURIComponent(to)}&date=${date}`
        );
        setFlights(res.data);
      } catch (err) {
        setError('No flights found or failed to fetch.');
      } finally {
        setLoading(false);
        setGlobalLoading(false); // Hide global loader
      }
    };
    if (from && to && date) fetchFlights();
  }, [from, to, date, setGlobalLoading]);

  const handleBookClick = (flightId) => {
    const user = JSON.parse(localStorage.getItem('user'));
    if (!user || !user.token) {
      // Save intended flightId for after login
      localStorage.setItem('pendingBookingFlightId', flightId);
      navigate('/login');
    } else {
      navigate(`/booking/${flightId}`);
    }
  };

  return (
    <div className="search-results-container">
      <button className="back-btn" onClick={onBack}>← Back</button>
      <h2>Search Results</h2>
      {loading && <div className="loader">Loading...</div>}
      {error && <div className="error">{error}</div>}
      {!loading && !error && flights.length === 0 && (
        <div className="no-results">No flights found.</div>
      )}
      <div className="results-list">
        {flights.map(flight => (
          <div className="result-card" key={flight.id}>
            <h3>{flight.airline}</h3>
            <p><strong>From:</strong> {flight.departure}</p>
            <p><strong>To:</strong> {flight.destination}</p>
            <p><strong>Date:</strong> {flight.departureDate}</p>
            <p><strong>Departure:</strong> {new Date(flight.departureTime).toLocaleTimeString()}</p>
            <p><strong>Arrival:</strong> {new Date(flight.arrivalTime).toLocaleTimeString()}</p>
            <p><strong>Available Seats:</strong> {flight.availableSeats}</p>
            <p><strong>Price:</strong> ₹{flight.price}</p>
            <button className="book-btn" onClick={() => handleBookClick(flight.id)}>Book</button>
          </div>
        ))}
      </div>
    </div>
  );
}

export default SearchResults;