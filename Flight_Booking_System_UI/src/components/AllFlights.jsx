import React, { useState, useEffect } from 'react';
import axios from 'axios';
import '../pages/AdminDashboard.css';
import { useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import { useLoader } from '../utils/LoaderContext';
import Swal from 'sweetalert2';

function AllFlights() {
const [flights, setFlights] = useState([]);
const [availableSeats, setAvailableSeats] = useState({});
const [error, setError] = useState('');
const navigate = useNavigate();
const user = JSON.parse(localStorage.getItem('user'));
const isLoggedIn = user?.isLoggedIn;
const isAdmin = isLoggedIn && user?.role === 'ADMIN';
const { setLoading } = useLoader();
  

const handleDelete = async (id) => {
  Swal.fire({
    title: 'Delete Flight',
    text: 'Are you sure you want to delete this flight?',
    icon: 'warning',
    showCancelButton: true,
    confirmButtonColor: '#d33',
    cancelButtonColor: '#3085d6',
    confirmButtonText: 'Yes, delete it',
    cancelButtonText: 'Cancel'
  }).then(async (result) => {
    if (result.isConfirmed) {
      const token = user?.token;
      if (!token) {
        toast.error('Unauthorized: No token found.');
        return;
      }

      try {
        await axios.delete(`http://localhost:8080/flights/delete/${id}`, {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        });

        toast.success('Flight deleted successfully!');
        setFlights((prev) => prev.filter((flight) => flight.id !== id));
      } catch (err) {
        console.error('Delete error:', err);
        toast.error('Failed to delete flight.');
        setError('Failed to delete flight.');
      }
    }
  });
};

  useEffect(() => {
    const fetchFlights = async () => {
      setLoading(true); // Show loader
      try {
        console.log(user);
        const response = await axios.get('http://localhost:8080/flights/all');
        setFlights(response.data);
        setError('');
        toast.success('Flights fetched successfully!');
      } catch (err) {
        console.error('Fetch error:', err);
        toast.error('Failed to fetch flights.');
        setError('Failed to fetch flights.');
      } finally {
        setLoading(false); // Hide loader
      }
    };

    fetchFlights();
  }, []);

  useEffect(() => {
    const fetchSeatsData = async () => {
      try {
        const seatsData = await Promise.all(
          flights.map((flight) =>
            axios
              .get(`http://localhost:8080/seats/available/${flight.id}`)
              .then((res) => ({ id: flight.id, available: res.data.length }))
              .catch(() => ({ id: flight.id, available: 'N/A' }))
          )
        );

        const seatMap = {};
        seatsData.forEach(({ id, available }) => {
          seatMap[id] = available;
        });

        setAvailableSeats(seatMap);
      } catch (err) {
        console.error('Fetch seats error:', err);
        toast.error('Failed to fetch seats data.');
      }
    };

    if (flights.length > 0) {
      fetchSeatsData();
    }
  }, [flights]);

  return (
    <div className="admin-content">
      <h2>All Flights</h2>
      {error && <p className="error">{error}</p>}

      {flights.length > 0 ? (
        <div className="flight-list">
          {flights.map((flight) => (
            <div key={flight.id} className="flight-card">
              <h3>{flight.airline}</h3>
              <p><strong>ID:</strong> {flight.id}</p>
              <p><strong>From:</strong> {flight.departure}</p>
              <p><strong>To:</strong> {flight.destination}</p>
              <p><strong>Departure Date:</strong> {flight.departureDate}</p>
              <p><strong>Departure Time:</strong> {new Date(flight.departureTime).toLocaleString()}</p>
              <p><strong>Arrival Time:</strong> {new Date(flight.arrivalTime).toLocaleString()}</p>
              {isAdmin ? (
                <p><strong>Total Seats:</strong> {flight.availableSeats}</p>
              ) : null}
              <p><strong>Available Seats:</strong> {availableSeats[flight.id] ?? 'Loading...'}</p>
              <p><strong>Price:</strong> ₹{flight.price}</p>

              <div className="flight-actions">
                {isAdmin ? (
                  <>
                    <button onClick={() => navigate(`/admin/edit-flight/${flight.id}`)}>Edit</button>
                    <button onClick={() => handleDelete(flight.id)}>Delete</button>
                  </>
                ) : (
                  <button onClick={() => navigate(`/booking/${flight.id}`)}>Book</button>
                )}
              </div>
            </div>
          ))}
        </div>
      ) : (
        !error && <p>No flights available.</p>
      )}
    </div>
  );
}

export default AllFlights;