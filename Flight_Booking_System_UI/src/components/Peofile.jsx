import React, { useState, useEffect } from 'react';
import axios from 'axios';
import './Profile.css';
import { getEmailFromToken } from '../utils/jwtUserName';
import Navbar from './navbar/navbar';
import Swal from 'sweetalert2';

function Profile() {
  const [user, setUser] = useState({
    fullName: '',
    email: '',
    role: '',
  });

  const [extra, setExtra] = useState({
    phone: '',
    nationality: '',
    dateOfBirth: '',
    frequentFlyer: '',
    mealPreference: '',
  });

  const [editing, setEditing] = useState(false);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const storedUser = JSON.parse(localStorage.getItem('user'));
    const token = storedUser?.token;
    const email = getEmailFromToken(token);
    if (!email) return;

    axios
      .get(`http://localhost:8080/getProfileByEmail/${email}`, {
        headers: {
          Authorization: `Bearer ${token}`,
        },
      })
      .then((res) => {
        const profile = {
          fullName: res.data.fullName || '',
          email: res.data.email || '',
          role: res.data.role || '',
        };
        setUser(profile);

        const existingExtra = JSON.parse(localStorage.getItem('profileExtra')) || {};
        const combined = { ...existingExtra, ...profile };
        setExtra(existingExtra);
        localStorage.setItem('profileExtra', JSON.stringify(combined));
      });
  }, []);

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    if (name in user) {
      setUser((prev) => ({ ...prev, [name]: value }));
    } else {
      setExtra((prev) => ({ ...prev, [name]: value }));
    }
  };

  const handleSave = async () => {
    setLoading(true);
    try {
      const updatedProfile = {
        ...extra,
        fullName: user.fullName,
        email: user.email,
        role: user.role,
      };

      localStorage.setItem('profileExtra', JSON.stringify(updatedProfile));
      setEditing(false);

      await Swal.fire({
        icon: 'success',
        title: 'Profile Updated',
        text: 'Your changes have been saved.',
        timer: 2000,
        showConfirmButton: false,
      });
    } catch (err) {
      Swal.fire({
        icon: 'error',
        title: 'Update Failed',
        text: 'Something went wrong while saving your profile.',
      });
    }
    setLoading(false);
  };

  const handleEditConfirm = () => {
    Swal.fire({
      title: 'Edit Profile?',
      text: 'Are you sure you want to enable profile editing?',
      icon: 'question',
      showCancelButton: true,
      confirmButtonText: 'Yes, edit',
      cancelButtonText: 'No, cancel',
    }).then((result) => {
      if (result.isConfirmed) {
        setEditing(true);
      }
    });
  };

  return (
    <>
      <Navbar />
      <div className="profile-containerr">
        <h2>My Profile</h2>
        <div className="profile-cardd">
          <div className="profile-fields-inline">
            {[
              { label: 'Name', key: 'fullName', value: user.fullName },
              { label: 'Email', key: 'email', value: user.email, readOnly: true },
              { label: 'Role', key: 'role', value: user.role, readOnly: true },
              { label: 'Phone', key: 'phone', value: extra.phone },
              { label: 'Nationality', key: 'nationality', value: extra.nationality },
              { label: 'Date of Birth', key: 'dateOfBirth', value: extra.dateOfBirth, type: 'date' },
              { label: 'Frequent Flyer', key: 'frequentFlyer', value: extra.frequentFlyer },
              { label: 'Meal Preference', key: 'mealPreference', value: extra.mealPreference },
            ].map(({ label, key, value, readOnly, type }) => (
              <div className="profile-field" key={key}>
                <label>{label}:</label>
                {editing && !readOnly ? (
                  <input
                    type={type || 'text'}
                    name={key}
                    value={value}
                    onChange={handleInputChange}
                  />
                ) : (
                  <p>{value || '—'}</p>
                )}
              </div>
            ))}
          </div>

          <div className="profile-actions">
            {editing ? (
              <>
                <button onClick={handleSave} disabled={loading}>
                  {loading ? 'Saving...' : 'Save'}
                </button>
                <button onClick={() => setEditing(false)} className="cancel-btn">
                  Cancel
                </button>
              </>
            ) : (
              <button onClick={handleEditConfirm}>Edit Profile</button>
            )}
          </div>
        </div>
      </div>
    </>
  );
}

export default Profile;