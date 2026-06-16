import React, { useState } from 'react';
import axios from 'axios';
import './BookFlightForm.css';
import { useLoader } from '../utils/LoaderContext';
import { toast } from 'react-toastify';
import Swal from 'sweetalert2';

function BookFlightForm({ flightId, onClose }) {
  const [passengers, setPassengers] = useState([{ name: '', age: '', gender: '' }]);
  const [loading, setLoading] = useState(false);
  const [success, setSuccess] = useState('');
  const [error, setError] = useState('');

  const { setLoading: setGlobalLoading } = useLoader();

  const handleChange = (idx, field, value) => {
    if (field === 'age' && value < 0) {
      toast.error('Age must be positive');
      return;
    }

    const updated = passengers.map((p, i) => (i === idx ? { ...p, [field]: value } : p));
    setPassengers(updated);
  };

  const addPassenger = () => {
    setPassengers([...passengers, { name: '', age: '', gender: '' }]);
  };

  const removePassenger = (idx) => {
    setPassengers(passengers.filter((_, i) => i !== idx));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    const confirm = await Swal.fire({
      title: 'Proceed to Payment?',
      text: 'Do you want to confirm your booking and continue to payment?',
      icon: 'question',
      showCancelButton: true,
      confirmButtonText: 'Yes, Book Now',
      cancelButtonText: 'Cancel',
    });

    if (!confirm.isConfirmed) return;

    setLoading(true);
    setError('');
    setSuccess('');
    setGlobalLoading(true);

    try {
      const user = JSON.parse(localStorage.getItem('user'));
      const token = user?.token;

      const res = await axios.post(
        `http://localhost:8080/bookings/${flightId}`,
        passengers,
        {
          headers: { Authorization: `Bearer ${token}` },
        }
      );

      const sessionUrl =
        res.data?.sessionUrl ||
        (Array.isArray(res.data) && res.data[0]?.sessionUrl);

      if (sessionUrl) {
        window.open(sessionUrl, '_blank');
        setSuccess('Redirecting to payment...');
      } else {
        setSuccess('Booking successful, but no payment session found.');
      }
    } catch (err) {
      setError('Booking failed. Please try again.');
    } finally {
      setLoading(false);
      setGlobalLoading(false);
    }
  };

  return (
    <div className="book-form-modal">
      <div className="book-form-container">
        <button className="close-btn" onClick={onClose}>×</button>
        <h2>Passenger Details</h2>
        <form onSubmit={handleSubmit}>
          {passengers.map((p, idx) => (
            <div className="passenger-row" key={idx}>
              <input
                type="text"
                placeholder="Name"
                value={p.name}
                onChange={e => handleChange(idx, 'name', e.target.value)}
                required
              />
              <input
                type="number"
                placeholder="Age"
                value={p.age}
                min="0"
                onChange={e => handleChange(idx, 'age', e.target.value)}
                required
              />
              <select
                value={p.gender}
                onChange={e => handleChange(idx, 'gender', e.target.value)}
                required
              >
                <option value="">Gender</option>
                <option>Male</option>
                <option>Female</option>
                <option>Other</option>
              </select>
              {passengers.length > 1 && (
                <button type="button" className="remove-btn" onClick={() => removePassenger(idx)}>−</button>
              )}
            </div>
          ))}
          <button type="button" className="add-btn" onClick={addPassenger}>+ Add Passenger</button>
          <button type="submit" className="submit-btn" disabled={loading}>
            {loading ? 'Booking...' : 'Book Now'}
          </button>
          {success && <div className="success">{success}</div>}
          {error && <div className="error">{error}</div>}
        </form>
      </div>
    </div>
  );
}

export default BookFlightForm;