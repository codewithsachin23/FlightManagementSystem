// import React, { useState } from 'react';
// import './Signup.css';

// function Signup() {
//   const [email, setEmail] = useState('');
//   const [password, setPassword] = useState('');
//   const [confirm, setConfirm] = useState('');
//   const handleSubmit = (e) => {
//     e.preventDefault();
//     // Add signup logic here
//     if(password !== confirm) {
//       alert('Passwords do not match');
//       return;
//     }
//     alert(`Signup with ${email}`);
//   };
//   return (
//     <div className="auth-container">
//       <form className="auth-form" onSubmit={handleSubmit}>
//         <h2>Sign Up</h2>
//         <input type="email" placeholder="Email" value={email} onChange={e => setEmail(e.target.value)} required />
//         <input type="password" placeholder="Password" value={password} onChange={e => setPassword(e.target.value)} required />
//         <input type="password" placeholder="Confirm Password" value={confirm} onChange={e => setConfirm(e.target.value)} required />
//         <button type="submit">Sign Up</button>
//       </form>
//     </div>
//   );
// }

// export default Signup;
import React, { useState } from 'react';
import './Signup.css';
import { useNavigate } from 'react-router-dom';
import Navbar from '../components/navbar/navbar';
import { toast } from 'react-toastify';
import { useLoader } from '../utils/LoaderContext';

function Signup() {
  const navigate = useNavigate();
  const { setLoading } = useLoader();
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirm, setConfirm] = useState('');
  const [role, setRole] = useState('PASSENGER'); // default role

  const handleSubmit = async (e) => {
    e.preventDefault();

    if (password !== confirm) {
     toast.error('Passwords do not match , Try again!');
      return;
    }

    const payload = {
      fullName,
      email,
      password,
      role
    };

    const fetchData = async () => {
      setLoading(true); // Show loader
      try {
        const response = await fetch('http://localhost:8080/signup', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json'
          },
          body: JSON.stringify(payload)
        });

        if (response.ok) {
        toast.success('Signup successful! Please login.');
          navigate('/login');
          // Optionally reset form or redirect
        } else {
          const error = await response.text();
          toast.error(`Signup failed: ${error}`);
        }
      } catch (err) {
        toast.error(`Signup failed: ${err.message}`);
      } finally {
        setLoading(false); // Hide loader
      }
    };

    fetchData();
  };

  return (
    <div>
      <Navbar />  
    <div className="auth-container">
      <form className="auth-form" onSubmit={handleSubmit}>
        <h2>Sign Up</h2>
        <input type="text" placeholder="Full Name" value={fullName} onChange={e => setFullName(e.target.value)} required />
        <input type="email" placeholder="Email" value={email} onChange={e => setEmail(e.target.value)} required />
        <input type="password" placeholder="Password" value={password} onChange={e => setPassword(e.target.value)} required />
        <input type="password" placeholder="Confirm Password" value={confirm} onChange={e => setConfirm(e.target.value)} required />
        <button type="submit">Sign Up</button>
      </form>
    </div>
    </div>
  );
}

export default Signup;
