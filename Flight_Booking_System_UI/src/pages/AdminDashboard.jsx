import React, { useState,useEffect } from 'react';
import axios from 'axios';
import { NavLink, Routes, Route } from 'react-router-dom';
import './AdminDashboard.css';
import { useNavigate } from 'react-router-dom'
import { toast } from 'react-toastify';
import AllFlights from '../components/AllFlights';
import { logout } from '../utils/logout';
import { useLoader } from '../utils/LoaderContext';
import Swal from 'sweetalert2';
//AddFlight component allows admin to add new flights

function AddFlight() {
  const [airline, setAirline] = useState('');
  const [origin, setOrigin] = useState('');
  const [destination, setDestination] = useState('');
  const [departure, setDeparture] = useState('');
  const [arrival, setArrival] = useState('');
  const [seats, setSeats] = useState('');
  const [price, setPrice] = useState('');
  const [message, setMessage] = useState('');
  const { setLoading } = useLoader();

  const handleSubmit = async (e) => {
    e.preventDefault();

    const user = JSON.parse(localStorage.getItem('user'));
    const token = user?.token;

    if (!token) {
      setMessage('Unauthorized: No token found.');
      return;
    }

    if (origin.trim().toLowerCase() === destination.trim().toLowerCase()) {
      toast.warning('Origin and destination cannot be the same.');
      return;
    }

    const departureDateTime = new Date(departure);
    const now = new Date();
    if (departureDateTime < now) {
      toast.warning('Departure date and time must be in the present or future.');
      return;
    }

    const arrivalDateTime = new Date(arrival);
    if (arrivalDateTime <= departureDateTime) {
      toast.warning('Arrival time must be after departure time.');
      return;
    }

    setLoading(true); // Show loader
    try {
      const flightData = {
        airline: airline,
        departure: origin,
        destination: destination,
        departureDate: departure.split('T')[0],
        departureTime: departure,
        arrivalTime: arrival,
        availableSeats: parseInt(seats),
        price: parseFloat(price),
        seats: [], // required by backend
      };

      const response = await axios.post('http://localhost:8080/flights/add', flightData, {
        headers: {
          Authorization: `Bearer ${token}`,
          'Content-Type': 'application/json',
        },
      });

      setMessage(`Flight added successfully: ID ${response.data.id}`);
      setAirline('');
      setOrigin('');
      setDestination('');
      setDeparture('');
      setArrival('');
      setSeats('');
      setPrice('');
    } catch (error) {
      setMessage('Failed to add flight. Please check your input or permissions.');
    } finally {
      setLoading(false); // Hide loader
    }
  };

  return (
    <div className="admin-content">
      <h2>Add Flight</h2>
      <form className="add-flight-form" onSubmit={handleSubmit}>
        <div className="form-row">
          <input
            type="text"
            placeholder="Airline Name"
            value={airline}
            onChange={e => setAirline(e.target.value)}
            required
          />
          <input
            type="text"
            placeholder="Origin"
            value={origin}
            onChange={e => setOrigin(e.target.value)}
            required
          />
          <input
            type="text"
            placeholder="Destination"
            value={destination}
            onChange={e => setDestination(e.target.value)}
            required
          />
        </div>
        <div className="form-row">
          <input
            type="datetime-local"
            value={departure}
            onChange={e => setDeparture(e.target.value)}
            required
          />
          <input
            type="datetime-local"
            value={arrival}
            onChange={e => setArrival(e.target.value)}
            required
          />
        </div>
        <div className="form-row">
          <input
            type="number"
            placeholder="Available Seats"
            value={seats}
            onChange={e => setSeats(e.target.value)}
            required
            min="50"
          />
          <input
            type="number"
            placeholder="Price"
            value={price}
            onChange={e => setPrice(e.target.value)}
            required
            min="0"
            step="0.01"
          />
        </div>
        <button type="submit">Add Flight</button>
      </form>
      {message && <p className="status-message">{message}</p>}
    </div>
  );
}


//ViewBookings component is a placeholder for viewing all bookings for a flight
function ViewAllUsers() {
  const [users, setUsers] = useState([]);

  useEffect(() => {
    axios.get('http://localhost:8080/getAllUser')
      .then(response => setUsers(response.data))
      .catch(error => console.error("Error fetching users:", error));
  }, []);

  const nonAdminUsers = users.filter(user => user.role !== 'ADMIN');
  return (
    <div className="admin-content">
      <h2>View Bookings</h2>
      {nonAdminUsers.length > 0 ? (
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Full Name</th>
              <th>Email</th>
              <th>Role</th>
            </tr>
          </thead>
          <tbody>
            {nonAdminUsers.map(user => (
              <tr key={user.id}>
                <td>{user.id}</td>
                <td>{user.fullName}</td>
                <td>{user.email}</td>
                <td>{user.role}</td>
              </tr>
            ))}
          </tbody>
        </table>
      ) : (
        <p>No non-admin users found.</p>
      )}
    </div>
  );
}
//getFlightDetails component allows admin to search for a flight by ID and view its details

function GetFlightDetails() {
  
  const [flightId, setFlightId] = useState('');
  const [flightData, setFlightData] = useState(null);
  const [error, setError] = useState('');

 

  const handleSearch = async (e) => {
    e.preventDefault();

    try {
      const response = await axios.get(`http://localhost:8080/flights/getflightdetails/${flightId}`);
      toast.success('Flight details fetched successfully!');
      setFlightData(response.data);
      setError('');
    } catch (err) {
      toast.error('Flight not found or an error occurred.');
      setFlightData(null);
      setError('Flight not found or an error occurred.');
    }
  };

  return (
    <div className="admin-content">
      <h2>Get Flight Details</h2>
      <form onSubmit={handleSearch} className="search-form">
        <input
          type="text"
          placeholder="Enter Flight ID"
          value={flightId}
          onChange={(e) => setFlightId(e.target.value)}
          required
        />
        <button type="submit">Search</button>
      </form>

      {error && <p className="error">{error}</p>}

      {flightData && (
        <div className="flight-details"  key={flightData.id}>
          <h3>Flight Information</h3>
          <p><strong>ID:</strong> {flightData.id}</p>
          <p><strong>Airline:</strong> {flightData.airline}</p>
          <p><strong>From:</strong> {flightData.departure}</p>
          <p><strong>To:</strong> {flightData.destination}</p>
          <p><strong>Departure Date:</strong> {flightData.departureDate}</p>
          <p><strong>Departure Time:</strong> {new Date(flightData.departureTime).toLocaleString()}</p>
          <p><strong>Arrival Time:</strong> {new Date(flightData.arrivalTime).toLocaleString()}</p>
          <p><strong>Available Seats:</strong> {flightData.availableSeats}</p>
          <p><strong>Price:</strong> ₹{flightData.price}</p>
        </div>
      )}
    </div>
  );
}


function GetSeatDetails() {
  const [seatId, setSeatId] = useState('');
  const [seatData, setSeatData] = useState(null);
  const [error, setError] = useState('');

  const handleSearch = async (e) => {
    e.preventDefault();

    const user = JSON.parse(localStorage.getItem('user'));
    const token = user?.token;

    if (!token) {
      setError('Unauthorized: No token found.');
      return;
    }

    try {
      const response = await axios.get(`http://localhost:8080/seats/details/${seatId}`, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });
      toast.success('Seat details fetched successfully!');
      setSeatData(response.data);
      setError('');
    } catch (err) {
      toast.error('Seat not found or unauthorized.');
      setSeatData(null);
      setError('Seat not found or unauthorized.');
    }
  };

  return (
    <div className="admin-content">
      <h2>Get Seat Details</h2>
      <form onSubmit={handleSearch} className="search-form">
        <input
          type="text"
          placeholder="Enter Seat ID"
          value={seatId}
          onChange={(e) => setSeatId(e.target.value)}
          required
        />
        <button type="submit">Search</button>
      </form>

      {error && <p className="error">{error}</p>}

      {seatData && (
        <div className="flight-details"  key={seatData.id}>
          <h3>Seat Information</h3>
          <p><strong>ID:</strong> {seatData.id}</p>
          <p><strong>Seat Number:</strong> {seatData.seatNumber}</p>
          <p><strong>Status:</strong> {seatData.status}</p>
          <p><strong>Price:</strong> ₹{seatData.price}</p>
          {/* <p><strong>Flight ID:</strong> {seatData.flight?.id}</p>
          <p><strong>Flight Airline:</strong> {seatData.flight?.airline}</p> */}
        </div>
      )}
    </div>
  );
}

function GetAllSeatForFlight() {
  const [flightId, setFlightId] = useState('');
  const [seats, setSeats] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  // New: seat counts
  const totalSeats = seats.length;
  const bookedSeats = seats.filter(seat => seat.status && seat.status.toLowerCase() === 'booked').length;
  const availableSeats = seats.filter(seat => seat.status && seat.status.toLowerCase() === 'available').length;

  const handleFetchSeats = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    setSeats([]);

    try {
      const response = await axios.get(`http://localhost:8080/seats/${flightId}`);
      setSeats(response.data);
      if (response.data.length === 0) setError('No seats found for this flight.');
    } catch (err) {
      setError('Failed to fetch seats. Please check the Flight ID.');
    }
    setLoading(false);
  };

  return (
    <div className="admin-content">
      <h2>Get All Seat Details</h2>
      <form onSubmit={handleFetchSeats} className="search-form">
        <input
          type="text"
          placeholder="Enter Flight ID"
          value={flightId}
          onChange={e => setFlightId(e.target.value)}
          required
        />
        <button type="submit" disabled={loading}>
          {loading ? 'Loading...' : 'Fetch Seats'}
        </button>
      </form>
      {error && <p className="error">{error}</p>}
      {seats.length > 0 && (
        <>
          <div style={{
            display: 'flex',
            gap: '2rem',
            margin: '1.5rem 0',
            fontWeight: 600,
            fontSize: '1.15rem'
          }}>
            <span>Total Seats: <span style={{ color: '#2563eb' }}>{totalSeats}</span></span>
            <span>Available Seats: <span style={{ color: '#22c55e' }}>{availableSeats}</span></span>
            <span>Booked Seats: <span style={{ color: '#e53e3e' }}>{bookedSeats}</span></span>
          </div>
          <table>
            <thead>
              <tr>
                <th>Seat ID</th>
                <th>Seat Number</th>
                <th>Status</th>
                <th>Price</th>
              </tr>
            </thead>
            <tbody>
              {seats.map(seat => (
                <tr key={seat.id}>
                  <td>{seat.id}</td>
                  <td>{seat.seatNumber}</td>
                  <td style={{
                    color:
                      seat.status && seat.status.toLowerCase() === 'available'
                        ? '#22c55e'
                        : seat.status && seat.status.toLowerCase() === 'booked'
                        ? '#e53e3e'
                        : '#222'
                  }}>
                    {seat.status}
                  </td>
                  <td>₹{seat.price}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </>
      )}
    </div>
  );
}

//New component: ViewAllBookingsByFlightId
function ViewAllBookingsByFlightId() {
  const [flightId, setFlightId] = useState('');
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleFetchBookings = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    setBookings([]);

    const user = JSON.parse(localStorage.getItem('user'));
    const token = user?.token;

    if (!token) {
      setError('Unauthorized: No token found.');
      setLoading(false);
      return;
    }

    try {
      const response = await axios.get(
        `http://localhost:8080/flights/bookings/viewAllBooking/${flightId}`,
        {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        }
      );
      setBookings(response.data);
      if (!response.data || response.data.length === 0) setError('No bookings found for this flight.');
    } catch (err) {
      setError('Failed to fetch bookings. Please check the Flight ID or your permissions.');
    }
    setLoading(false);
  };

  return (
    <div className="admin-content">
      <h2>View All Bookings By Flight ID</h2>
      <form onSubmit={handleFetchBookings} className="search-form">
        <input
          type="text"
          placeholder="Enter Flight ID"
          value={flightId}
          onChange={e => setFlightId(e.target.value)}
          required
        />
        <button type="submit" disabled={loading}>
          {loading ? 'Loading...' : 'Fetch Bookings'}
        </button>
      </form>
      {error && <p className="error">{error}</p>}
      {bookings.length > 0 && (
        <table>
          <thead>
            <tr>
              <th>Booking ID</th>
              <th>Passenger Name</th>
              <th>Email</th>
              <th>Seat Number</th>
              <th>Status</th>
              <th>Booking Date</th>
              <th>Check-In</th>
            </tr>
          </thead>
          <tbody>
            {bookings.map(booking => (
              <tr key={booking.id}>
                <td>{booking.id}</td>
                <td>{booking.passengerName}</td>
                <td>{booking.userEmail}</td>
                <td>{booking.seatNumber}</td>
                <td>{booking.status}</td>
                <td>
                  {booking.bookingDateTime
                    ? new Date(booking.bookingDateTime).toLocaleString()
                    : '—'}
                </td>
                <td>{booking.checkInStatus}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}

//admin dashboard component that contains the sidebar and routes for different admin functionalities

function AdminDashboard() {

const navigate = useNavigate();
   const handleLogout = async () => {
  await logout(navigate);
};
  return (
    <div className="admin-dashboard">
      <nav className="admin-sidebar">
        <NavLink to="/admin" className={({ isActive }) => `admin-title${isActive ? ' active' : ''}`}>Admin Dashboard</NavLink>
        <NavLink to="/admin/add-flight" className={({ isActive }) => isActive ? 'active' : ''}>Add Flight</NavLink>
        <NavLink to="/admin/ViewAllUsers" className={({ isActive }) => isActive ? 'active' : ''}>View All Users</NavLink>
        <NavLink to="/admin/all-flights" className={({ isActive }) => isActive ? 'active' : ''}>See All Flights</NavLink>
        <NavLink to="/admin/getFlightDetails" className={({ isActive }) => isActive ? 'active' : ''}>Get FLight Details</NavLink>
        <NavLink to="/admin/getSeatDetails" className={({ isActive }) => isActive ? 'active' : ''}>Get Seat Deatils</NavLink>
        <NavLink to="/admin/getAllSeatForFlight" className={({ isActive }) => isActive ? 'active' : ''}>Get all seat Details</NavLink>
        <NavLink to="/admin/viewAllBookingsByFlightId" className={({ isActive }) => isActive ? 'active' : ''}> View Bookings</NavLink>

        <button onClick={handleLogout} className="admin-logout-btn">Logout</button>
      </nav>
      <main className="admin-main">
        <Routes>
          <Route path="add-flight" element={<AddFlight />} />
          <Route path="ViewAllUsers" element={<ViewAllUsers />} />
          <Route path="all-flights" element={<AllFlights />} />
          <Route path="viewAllBookingsByFlightId" element={<ViewAllBookingsByFlightId />} />
           <Route path="getFlightDetails" element={<GetFlightDetails />} />
              <Route path="GetSeatDetails" element={<GetSeatDetails />} />
                <Route path="GetAllSeatForFlight" element={<GetAllSeatForFlight />} />
          <Route path="*" element={
            <div className="admin-content">
              <h2>Welcome, Admin!</h2>
              <p>Select an option from the menu.</p>
            </div>
          } />
        </Routes>
      </main>
    </div>
  );
}

export default AdminDashboard;

