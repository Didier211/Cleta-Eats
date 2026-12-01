import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import AuthForm from './AuthForm';
import './AuthForm.css';

const LoginPage = () => {
  const navigate = useNavigate();

  const handleLogin = async ({ correoElectronico, contrasena }) => {
    const response = await fetch('https://backendcletaeats.onrender.com/api/admin/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ correoElectronico, contrasena })
    });

    const data = await response.json();

    if (!response.ok) {
      // Lanza el error para que AuthForm lo muestre
      throw new Error(data.error || 'Error al iniciar sesión');
    }

    // Guardar datos del admin en localStorage
    localStorage.setItem('admin', JSON.stringify(data.admin));

    // Redirigir al dashboard (o página principal del admin)
    navigate('/dashboard');
  };

  return (
    <div className="auth-page">
      {/* Header con logo */}
      <header className="landing-header">
        <Link to="/" className="logo-container">
          <svg className="logo-icon" viewBox="0 0 100 100" fill="none" xmlns="http://www.w3.org/2000/svg">
            <path d="M25 50 L45 30" stroke="white" strokeWidth="8" strokeLinecap="round" />
            <path d="M25 50 L45 70" stroke="white" strokeWidth="8" strokeLinecap="round" />
            <path d="M75 50 L55 30" stroke="white" strokeWidth="8" strokeLinecap="round" />
            <path d="M75 50 L55 70" stroke="white" strokeWidth="8" strokeLinecap="round" />
            <circle cx="50" cy="22" r="5" fill="white" />
            <circle cx="50" cy="78" r="5" fill="white" />
          </svg>
          <span className="logo-text">CletaEats</span>
        </Link>
      </header>

      {/* Hero + Form */}
      <main className="auth-hero">
        <div className="auth-hero-text">
          <h1>Tu delivery<br /><em>de confianza</em></h1>
          <p>Somos el sitio #1 de delivery en costa rica y centroamerica, pedí lo que queras a donde queras y nosotros te lo llevamos.</p>
        </div>
        <div className="auth-hero-form">
          <AuthForm mode="login" onSubmit={handleLogin} />
        </div>
      </main>
    </div>
  );
};

export default LoginPage;
