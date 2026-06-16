import React from 'react';
import './Loader.css';

function Loader() {
  return (
    <div className="global-loader-overlay">
      <div className="global-loader-spinner"></div>
    </div>
  );
}

export default Loader;