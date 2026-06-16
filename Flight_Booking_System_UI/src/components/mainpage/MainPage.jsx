import React from 'react';
import './mainpage.css';
import image from '../../assets/image.jpg';

function MainPage({ onSearchClick }) {

  return (
    <section className="hero">
      <div className="hero-bg">
        <img src={image} alt="Flight" className="hero-image" />
        <div className="hero-overlay"></div>
      </div>
      <div className="hero-content">
        <h1>Experience the Joy of Flying</h1>
        <p>Book Flights with ease and enjoy the joy of flying</p>
        <button className="hero-btn" onClick={onSearchClick}>Search Flights</button>
      </div>
      <div className="features">
        <div>
          <img src="https://img.icons8.com/ios-filled/50/000000/airplane-take-off.png" alt="Easy Booking" />
          <h4>Easy Booking</h4>
          <p>Book Flights easily and conveniently from anywhere</p>
        </div>
        <div>
          <img src="https://img.icons8.com/ios-filled/50/000000/cheap-2.png" alt="Lowest prices" />
          <h4>Lowest prices</h4>
          <p>Search flight tickets with lowest prices</p>
        </div>
        <div>
          <img src="https://img.icons8.com/ios-filled/50/000000/gift.png" alt="Exclusive offers" />
          <h4>Exclusive offers</h4>
          <p>Get Great offers on flights</p>
        </div>
      </div>
      <div>
        <h2>Why Choose Us?</h2>
        <p>We offer the best flight booking experience with a user-friendly interface, competitive prices, and excellent customer service. Whether you're traveling for business or leisure, we have the perfect flight for you.</p>
        <button className="hero-btn">Learn More</button>
      </div>
    </section>
  );
}

export default MainPage;