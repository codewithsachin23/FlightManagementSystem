import React, { useState } from 'react';
import './Search.css';
import { useLocation } from 'react-router-dom';
import { toast } from 'react-toastify';
import { useLoader } from '../utils/LoaderContext';

function Search({ onClose, onSubmit }) {
  const [from, setFrom] = useState('');
  const [to, setTo] = useState('');
  const [date, setDate] = useState('');
  const location = useLocation();
  const { setLoading } = useLoader();

  const handleSubmit = (e) => {
    e.preventDefault();
      if (from.trim().toLowerCase() === to.trim().toLowerCase()) {
      toast.error('Location cannot be the same');
      return;
    }
    setLoading(true); // Show loader
    onSubmit({ from, to, date });
    setLoading(false); // Hide loader
  };

  return (
    <div className="search-container">
      <button className="close-btn" onClick={onClose}>×</button>
      <h2>Search Flights</h2>
      <form className="search-form" onSubmit={handleSubmit}>
        <input
          type="text"
          placeholder="From"
          value={from}
          onChange={e => setFrom(e.target.value)}
          required
        />
        <input
          type="text"
          placeholder="To"
          value={to}
          onChange={e => setTo(e.target.value)}
          required
        />
        <input
          type="date"
          value={date}
          onChange={e => setDate(e.target.value)}
          required
        />
        <button type="submit">Search</button>
      </form>
    </div>
  );
}

export default Search;