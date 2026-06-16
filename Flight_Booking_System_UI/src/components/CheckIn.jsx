import React, { useState } from 'react';
import axios from 'axios';
import './CheckIn.css';
import Navbar from './navbar/navbar';
import { ToastContainer, toast } from 'react-toastify';
import 'react-toastify/dist/ReactToastify.css';
import { getEmailFromToken } from '../utils/jwtUserName';
import Swal from 'sweetalert2';

function CheckIn() {
  const [referenceId, setReferenceId] = useState('');
  const [booking, setBooking] = useState(null);
  const [loading, setLoading] = useState(false);
  const [checkedIn, setCheckedIn] = useState(false);
  const [allCheckIns, setAllCheckIns] = useState([]);
  const [activeTab, setActiveTab] = useState('makeCheckIn');
  const user = JSON.parse(localStorage.getItem('user'));

  const handleSearch = async (e) => {
    e.preventDefault();
    setBooking(null);
    setCheckedIn(false);
    setLoading(true);

    if (!/^\d{6}$/.test(referenceId)) {
      toast.error('Reference ID must be exactly 6 digits');
      setLoading(false);
      return;
    }

    try {
      const token = user?.token;
      const res = await axios.get(
        `http://localhost:8080/bookings/searchBooking/${referenceId}`,
        {
          headers: { Authorization: `Bearer ${token}` },
        }
      );
      setBooking(res.data);
    } catch (err) {
      toast.error('Booking not found. Please check your reference ID.');
    }
    setLoading(false);
  };

  const handleCheckIn = async () => {
    const confirmResult = await Swal.fire({
      title: 'Confirm Check-In?',
      text: 'Once you check in, your seat will be locked.',
      icon: 'warning',
      showCancelButton: true,
      confirmButtonColor: '#3085d6',
      cancelButtonColor: '#d33',
      confirmButtonText: 'Yes, check me in!',
    });

    if (!confirmResult.isConfirmed) {
      toast.info('Check-in canceled.');
      return;
    }

    setLoading(true);
    try {
      const token = user?.token;
      const res = await axios.post(
        `http://localhost:8080/check/checking/${referenceId}`,
        {},
        {
          headers: { Authorization: `Bearer ${token}` },
        }
      );

      if (typeof res.data === 'string' && res.data.includes('Already')) {
        toast.info('You are already checked in.');
        setCheckedIn(true);
      } else if (res.data?.status === 'CHECKED_IN') {
        toast.success('Check-in successful! Have a nice flight.');
        setCheckedIn(true);
        setBooking((b) => ({ ...b, ...res.data }));
      } else {
        toast.error('Check-in failed. Please try again.');
      }
    } catch (err) {
      if (err.response?.status === 403) {
        toast.warning('Access denied: This booking does not belong to you.');
      }
    }
    setLoading(false);
  };

  const handleFetchAllCheckIns = async () => {
    setLoading(true);
    setAllCheckIns([]);
    try {
      const token = user?.token;
      const email = getEmailFromToken(token);
      if (!email) return;

      const res = await axios.get(
        `http://localhost:8080/check/getAllCheckIn/${email}`,
        {
          headers: { Authorization: `Bearer ${token}` },
        }
      );

      const sorted = res.data.sort((a, b) => new Date(b.checkInTime) - new Date(a.checkInTime));
      setAllCheckIns(sorted);

      if (sorted.length === 0) {
        toast.info('No check-in tickets found.');
      }
    } catch (err) {
      toast.error('Failed to fetch check-in tickets.');
    }
    setLoading(false);
  };

  return (
    <>
      <Navbar />
      <div className="checkin-container">
        <h2>Flight Check-In</h2>
        <div className="option-bar">
          <button
            className={`option-btn${activeTab === 'makeCheckIn' ? ' active' : ''}`}
            onClick={() => setActiveTab('makeCheckIn')}
            disabled={activeTab === 'makeCheckIn'}
          >
            Make Check-In
          </button>
          <button
            className={`option-btn${activeTab === 'all' ? ' active' : ''}`}
            onClick={() => {
              setActiveTab('all');
              if (allCheckIns.length === 0) handleFetchAllCheckIns();
            }}
            disabled={activeTab === 'all'}
          >
            View All Check-Ins
          </button>
        </div>

        {activeTab === 'makeCheckIn' && (
          <>
            <div className="checkin-subheading">
              Make check-in for flight by searching by your reference ID
            </div>
            <form onSubmit={handleSearch} className="checkin-form">
              <input
                type="text"
                placeholder="Enter Reference ID"
                value={referenceId}
                onChange={(e) => setReferenceId(e.target.value)}
                required
              />
              <button type="submit" disabled={loading}>Search</button>
            </form>
            {loading && <div className="loader">Loading...</div>}
            {booking && (
              <div className="booking-details">
                <h3>Booking Details</h3>
                <p><strong>Name:</strong> {booking.passengerName}</p>
                <p><strong>Flight:</strong> {booking.flightName || booking.flightId}</p>
                <p><strong>From:</strong> {booking.departure}</p>
                <p><strong>To:</strong> {booking.destination}</p>
                <p><strong>Seat:</strong> {booking.seatNumber}</p>
                <p><strong>Status:</strong> {checkedIn || booking.checkInStatus === 'CHECKED_IN' ? 'Checked-In' : booking.status}</p>
                {booking.checkInTime && <p><strong>Check-In Time:</strong> {new Date(booking.checkInTime).toLocaleString()}</p>}
                {booking.boardingPassId && <p><strong>Boarding Pass:</strong> {booking.boardingPassId}</p>}
                {!checkedIn && booking.status === 'CONFIRMED' && (
                  <button className="checkin-btn" onClick={handleCheckIn} disabled={loading}>Check-In</button>
                )}
                {checkedIn && <div className="success">Check-in successful! 🛫</div>}
              </div>
            )}
          </>
        )}

        {activeTab === 'all' && (
          <div className="all-checkins-list">
            <h3>My Check-In Tickets</h3>
            {loading && <div className="loader">Loading...</div>}
            {allCheckIns.length === 0 && !loading && <div>No check-in tickets found.</div>}
            {allCheckIns.length > 0 && (
              <ul>
                {allCheckIns.map((ci, idx) => (
                  <li key={ci.id || idx} className="checkin-ticket">
  <div className="ticket-header">
    <span className="ticket-flight">
       <strong>{ci.flightName || `Flight ${ci.flightId}`}</strong>
    </span>
    {idx === 0 && <span className="recent-badge">Recent Check-In Seat</span>}
  </div>
  <div className="ticket-info-grid">
    <div><strong>Passenger:</strong> {ci.passengerName}</div>
    <div><strong>From:</strong> {ci.departure}</div>
    <div><strong>To:</strong> {ci.destination}</div>
    <div><strong>Seat:</strong> {ci.seatNumber}</div>
    <div><strong>Status:</strong> {ci.checkInStatus}</div>
    <div><strong>Boarding Pass:</strong> {ci.boardingPassId || 'N/A'}</div>
    <div className="ticket-time">
      <strong>Check-In Time:</strong><br />
      {ci.checkInTime ? new Date(ci.checkInTime).toLocaleString() : 'N/A'}
    </div>
  </div>
</li>
                ))}
              </ul>
            )}
          </div>
        )}
      </div>
      <ToastContainer position="top-center" autoClose={3000} hideProgressBar />
    </>
  );
}

export default CheckIn;