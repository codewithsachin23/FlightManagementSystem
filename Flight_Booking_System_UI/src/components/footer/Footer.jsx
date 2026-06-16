import React from 'react';  
import './Footer.css';

function Footer() {
    return (
        <footer className="footer">
            <div className="footer-content">
                <div className="footer-section contact">
                    <h3>Contact Us</h3>
                    <p>Join our happy travelers and find the best accommodation deals for you</p>
                    <div className="footer-socials">
                        <span>Socials</span>
                        <div className="footer-social-icons">
                            <a href="#" aria-label="Facebook" className="footer-icon fb"></a>
                            <a href="#" aria-label="X" className="footer-icon x"></a>
                            <a href="#" aria-label="YouTube" className="footer-icon yt"></a>
                        </div>
                    </div>
                </div>
                <div className="footer-section pages">
                    <h4>Pages</h4>
                    <ul>
                        <li><a href="#">Home</a></li>
                        <li><a href="#">About us</a></li>
                        <li><a href="#">Search</a></li>
                        <li><a href="#">Contact</a></li>
                        <li><a href="#">FAQ</a></li>
                    </ul>
                </div>
                <div className="footer-section other-pages">
                    <h4>Other Pages</h4>
                    <ul>
                        <li><a href="#">Privacy Policy</a></li>
                        <li><a href="#">Careers</a></li>
                        <li><a href="#">Terms & Conditions</a></li>
                        <li><a href="#">Refund</a></li>
                    </ul>
                </div>
                <div className="footer-section payment-methods">
                    <h4>Payment Methods</h4>
                    <div className="footer-payments">
                        <span className="pm visa"></span>
                        <span className="pm mc"></span>
                        <span className="pm applepay"></span>
                        <span className="pm paypal"></span>
                        <span className="pm paypak"></span>
                    </div>
                </div>
            </div>
            <div className="footer-bottom">
                Copyright 2025 tripbooking.pk. All rights reserved
            </div>
        </footer>
    );
}

export default Footer;