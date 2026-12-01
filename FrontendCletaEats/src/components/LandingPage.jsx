import React from 'react';
import { Link } from 'react-router-dom';
import './LandingPage.css';
import heroImage from '../assets/hero-image.png';

const LandingPage = () => {
  return (
    <div className="landing-container">
      {/* Navbar/Header */}
      <header className="landing-header">
        <div className="logo-container">
          <svg className="logo-icon" viewBox="0 0 100 100" fill="none" xmlns="http://www.w3.org/2000/svg" style={{ width: '40px', height: '40px' }}>
            <path d="M25 50 L45 30" stroke="white" strokeWidth="8" strokeLinecap="round" />
            <path d="M25 50 L45 70" stroke="white" strokeWidth="8" strokeLinecap="round" />
            <path d="M75 50 L55 30" stroke="white" strokeWidth="8" strokeLinecap="round" />
            <path d="M75 50 L55 70" stroke="white" strokeWidth="8" strokeLinecap="round" />
            <circle cx="50" cy="22" r="5" fill="white" />
            <circle cx="50" cy="78" r="5" fill="white" />
          </svg>
          <span className="logo-text">CletaEats</span>
        </div>
      </header>

      {/* Main Hero Section */}
      <main className="hero-section">
        <div className="hero-content">
          <h1 className="hero-title">
            Tu delivery<br /><span className="hero-title-italic">de confianza</span>
          </h1>
          <p className="hero-subtitle">
            Somos el sitio #1 de delivery en costa rica y centroamerica, pedí lo que queras a donde queras y nosotros te lo llevamos.
          </p>
          <div className="hero-buttons">
            <Link to="/login" className="btn btn-primary">INICIAR SESION</Link>
            <Link to="/register" className="btn btn-secondary">REGISTRATE</Link>
          </div>
        </div>

        <div className="hero-image-container">
          <img src={heroImage} alt="Delicious food variety" className="hero-image" />
        </div>
      </main>
    </div>
  );
};

export default LandingPage;
