import React, { useEffect, useState } from 'react';
import axios from 'axios';
import './UserBookings.css';
import { getEmailFromToken } from '../utils/jwtUserName';
import Navbar from './navbar/navbar';
import { useLoader } from '../utils/LoaderContext';
import Swal from 'sweetalert2';

function UserBookings() {
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);
  const [filter, setFilter] = useState('CONFIRMED');
  const { setLoading: setGlobalLoading } = useLoader();

  useEffect(() => {
    const fetchBookings = async () => {
      setGlobalLoading(true);
      try {
        const user = JSON.parse(localStorage.getItem('user'));
        const token = user?.token;
        const email = getEmailFromToken(token);
        if (!email) return;

        const response = await axios.get(
          `http://localhost:8080/bookings/getBookingByUser/${email}`,
          {
            headers: { Authorization: `Bearer ${token}` },
          }
        );
        setBookings(response.data);
      } catch (error) {
        console.error('Error fetching bookings:', error);
      } finally {
        setGlobalLoading(false);
        setLoading(false);
      }
    };

    fetchBookings();
  }, []);

 const handleCancelBooking = async (referenceId) => {
  const result = await Swal.fire({
    title: 'Are you sure?',
    text: 'Do you want to cancel this booking?',
    icon: 'warning',
    showCancelButton: true,
    confirmButtonColor: '#d33',
    cancelButtonColor: '#3085d6',
    confirmButtonText: 'Yes, cancel it'
  });

  if (result.isConfirmed) {
    try {
      const user = JSON.parse(localStorage.getItem('user'));
      const token = user?.token;

      const response = await axios.put(
        `http://localhost:8080/bookings/bookingCancel/${referenceId}`,
        {},
        {
          headers: { Authorization: `Bearer ${token}` },
        }
      );

      // Use backend message for user-friendly feedback
      const serverMessage = response.data;

      Swal.fire({
        title: 'Response',
        text: serverMessage,
        icon: serverMessage.includes('Canceled') ? 'success' :
              serverMessage.includes('already') ? 'info' :
              serverMessage.includes('Check') ? 'warning' :
              'error'
      });

      if (serverMessage.includes('Canceled')) {
        setBookings(prev =>
          prev.map(b =>
            b.referenceId === referenceId ? { ...b, status: 'CANCELLED' } : b
          )
        );
      }
    } catch (error) {
      console.error('Cancellation failed:', error);
      Swal.fire('Error', 'Failed to cancel booking. Try again later.', 'error');
    }
  }
};

  const filteredBookings = bookings.filter(b => b.status === filter);

  const renderBookingList = () =>
    filteredBookings.length === 0 ? (
      <p>No bookings in "{filter}" status.</p>
    ) : (
      filteredBookings.map((booking) => {
        const bookingDate = new Date(booking.bookingDateTime);
        const dateStr = bookingDate.toLocaleDateString();
        const timeStr = bookingDate.toLocaleTimeString();

        return (
          <div key={booking.referenceId} className="ticket-card">
            <div className="ticket-header">
              <div className="ticket-header-section left">
                <span className="ticket-label">From</span>
                <span className="ticket-value">{booking.departure}</span>
              </div>
              <div className="ticket-header-section center">
                <span className="flight-name">{booking.flightName || `Flight ${booking.flightId}`}</span>
              </div>
              <div className="ticket-header-section right">
                <span className="ticket-label">To</span>
                <span className="ticket-value">{booking.destination}</span>
              </div>
             
            </div>
            <div className="ticket-body">
              <div className="ticket-details-row">
                <div className="ticket-detail"><strong>Name:</strong> {booking.passengerName}</div>
                <div className="ticket-detail"><strong>Age:</strong> {booking.age}</div>
                <div className="ticket-detail"><strong>Gender:</strong> {booking.gender}</div>
              </div>
              <div className="ticket-details-row">
                <div className="ticket-detail"><strong>Date of Booking:</strong> {dateStr}</div>
                <div className="ticket-detail"><strong>Time of Booking:</strong> {timeStr}</div>
              </div>
              <div className="ticket-details-row">
                <div className="ticket-detail"><strong>Email:</strong> {booking.userEmail}</div>
                <div className="ticket-detail"><strong>Seat:</strong> {booking.seatNumber} (ID: {booking.seatId})</div>
                <div className="ticket-detail"><strong>Price:</strong> ₹{booking.price.toFixed(2)}</div>
                <div className="ticket-detail"><strong>Reference ID:</strong> {booking.referenceId}</div>
                <div className="ticket-detail"><strong>checkInStatus:</strong> {booking.checkInStatus}</div>
              </div>
              <div className="ticket-footer">
                <span className={`status ${booking.status.toLowerCase()}`}>{booking.status}</span>
                {filter === 'CONFIRMED' && (
                  <div className="cancel-btn-wrapper">
                    <button
                      className="cancel-btn"
                      onClick={() => handleCancelBooking(booking.referenceId)}
                    >
                      Cancel Booking
                    </button>
                  </div>
                )}
              </div>
            </div>
          </div>
        );
      })
    );

  return (
    <>
      <Navbar />
      <div className="bookings-container">
        <h2>🎟️ Your Bookings</h2>

        <div className="filter-buttons">
          {['CONFIRMED', 'PENDING', 'CANCELLED'].map(status => (
            <button
              key={status}
              className={`filter-btn ${filter === status ? 'active' : ''}`}
              onClick={() => setFilter(status)}
            >
              {status}
            </button>
          ))}
        </div>

        {loading ? <p>Loading bookings...</p> : renderBookingList()}
      </div>
    </>
  );
}

export default UserBookings;