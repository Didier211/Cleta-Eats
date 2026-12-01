import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import Sidebar from './Sidebar';
import './Dashboard.css';

const Dashboard = () => {
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const navigate = useNavigate();

  const handleLogout = () => {
    localStorage.removeItem('admin');
    navigate('/login');
  };

  const menuItems = [
    {
      label: 'Gestionar clientes',
      icon: (
        <svg viewBox="0 0 64 64" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round">
          <rect x="14" y="8" width="36" height="48" rx="4" />
          <circle cx="32" cy="28" r="8" />
          <path d="M20 48c0-6 5-10 12-10s12 4 12 10" />
        </svg>
      ),
      path: '/clientes'
    },
    {
      label: 'Gestionar repartidores',
      icon: (
        <svg viewBox="0 0 64 64" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round">
          <rect x="4" y="16" width="34" height="24" rx="3" />
          <path d="M38 24h12l8 10v6h-20v-16z" />
          <circle cx="16" cy="44" r="5" />
          <circle cx="48" cy="44" r="5" />
          <line x1="21" y1="44" x2="43" y2="44" />
        </svg>
      ),
      path: '/repartidores'
    },
    {
      label: 'Gestionar restaurantes',
      icon: (
        <svg viewBox="0 0 64 64" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round">
          <path d="M8 28h48v24a4 4 0 01-4 4H12a4 4 0 01-4-4V28z" />
          <path d="M8 28L16 8h32l8 20" />
          <path d="M14 8h36" />
          <line x1="32" y1="28" x2="32" y2="56" />
          <path d="M16 16c4-4 8 0 8 0s4-4 8 0" />
          <path d="M32 16c4-4 8 0 8 0s4-4 8 0" />
        </svg>
      ),
      path: '/restaurantes'
    },
    {
      label: 'Gestionar pedidos',
      icon: (
        <svg viewBox="0 0 64 64" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round">
          <path d="M12 20l-4 28h48l-4-28" />
          <path d="M20 20V14a12 12 0 0124 0v6" />
          <line x1="28" y1="32" x2="28" y2="40" />
          <line x1="36" y1="32" x2="36" y2="40" />
        </svg>
      ),
      path: '/pedidos'
    },
    {
      label: 'Gestionar reportes',
      icon: (
        <svg viewBox="0 0 64 64" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round">
          <rect x="10" y="6" width="36" height="52" rx="4" />
          <line x1="18" y1="18" x2="38" y2="18" />
          <line x1="18" y1="26" x2="38" y2="26" />
          <line x1="18" y1="34" x2="30" y2="34" />
          <rect x="30" y="32" width="20" height="22" rx="3" />
          <line x1="36" y1="44" x2="36" y2="54" />
          <line x1="40" y1="40" x2="40" y2="54" />
          <line x1="44" y1="48" x2="44" y2="54" />
        </svg>
      ),
      path: '/reportes'
    }
  ];

  return (
    <div className="dashboard-container">
      {/* Sidebar */}
      <Sidebar
        isOpen={sidebarOpen}
        onClose={() => setSidebarOpen(false)}
        onLogout={handleLogout}
      />

      {/* Top Navbar */}
      <header className="dashboard-navbar">
        <button className="navbar-btn hamburger-btn" onClick={() => setSidebarOpen(true)} aria-label="Abrir menú">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round">
            <line x1="3" y1="6" x2="21" y2="6" />
            <line x1="3" y1="12" x2="21" y2="12" />
            <line x1="3" y1="18" x2="21" y2="18" />
          </svg>
        </button>

        <div className="navbar-logo">
          <svg className="navbar-logo-icon" viewBox="0 0 100 100" fill="none">
            <path d="M25 50 L45 30" stroke="white" strokeWidth="8" strokeLinecap="round" />
            <path d="M25 50 L45 70" stroke="white" strokeWidth="8" strokeLinecap="round" />
            <path d="M75 50 L55 30" stroke="white" strokeWidth="8" strokeLinecap="round" />
            <path d="M75 50 L55 70" stroke="white" strokeWidth="8" strokeLinecap="round" />
            <circle cx="50" cy="22" r="5" fill="white" />
            <circle cx="50" cy="78" r="5" fill="white" />
          </svg>
          <span>CletaEats</span>
        </div>

        <button className="navbar-btn logout-btn" onClick={handleLogout} aria-label="Cerrar sesión">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
            <path d="M18.36 6.64a9 9 0 11-12.73 0" />
            <line x1="12" y1="2" x2="12" y2="12" />
          </svg>
        </button>
      </header>

      {/* Main Content */}
      <main className="dashboard-main">
        <div className="dashboard-welcome">
          <h1>Bienvenido(a)</h1>
          <p>¿Qué quieres hacer hoy?</p>
        </div>

        <div className="dashboard-grid">
          {menuItems.map((item, index) => (
            <button
              key={index}
              className="dashboard-card"
              onClick={() => navigate(item.path)}
            >
              <div className="card-icon">{item.icon}</div>
              <span className="card-label">{item.label}</span>
            </button>
          ))}
        </div>
      </main>
    </div>
  );
};

export default Dashboard;
