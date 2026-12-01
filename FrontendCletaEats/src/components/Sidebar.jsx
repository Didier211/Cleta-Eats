import React from 'react';
import { useNavigate } from 'react-router-dom';
import './Sidebar.css';

const Sidebar = ({ isOpen, onClose, onLogout }) => {
  const navigate = useNavigate();

  const handleNavigate = (path) => {
    onClose();
    navigate(path);
  };

  const menuItems = [
    {
      label: 'Clientes',
      icon: (
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
          <rect x="5" y="2" width="14" height="20" rx="2" />
          <circle cx="12" cy="10" r="3" />
          <path d="M7 20c0-3 2-5 5-5s5 2 5 5" />
        </svg>
      ),
      path: '/clientes'
    },
    {
      label: 'Repartidores',
      icon: (
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
          <rect x="1" y="6" width="13" height="10" rx="1" />
          <path d="M14 9h4l3 3v4h-7V9z" />
          <circle cx="6" cy="18" r="2" />
          <circle cx="18" cy="18" r="2" />
        </svg>
      ),
      path: '/repartidores'
    },
    {
      label: 'Restaurantes',
      icon: (
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
          <path d="M3 11h18v9a2 2 0 01-2 2H5a2 2 0 01-2-2v-9z" />
          <path d="M3 11L6 3h12l3 8" />
          <line x1="12" y1="11" x2="12" y2="22" />
        </svg>
      ),
      path: '/restaurantes'
    },
    {
      label: 'Pedidos',
      icon: (
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
          <path d="M6 8l-2 12h16l-2-12" />
          <path d="M8 8V6a4 4 0 018 0v2" />
        </svg>
      ),
      path: '/pedidos'
    },
    {
      label: 'Reportes',
      icon: (
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
          <rect x="4" y="2" width="14" height="20" rx="2" />
          <line x1="8" y1="7" x2="14" y2="7" />
          <line x1="8" y1="11" x2="14" y2="11" />
          <line x1="8" y1="15" x2="11" y2="15" />
        </svg>
      ),
      path: '/reportes'
    }
  ];

  return (
    <>
      {/* Overlay oscuro */}
      <div
        className={`sidebar-overlay ${isOpen ? 'active' : ''}`}
        onClick={onClose}
      />

      {/* Sidebar */}
      <aside className={`sidebar ${isOpen ? 'open' : ''}`}>
        {/* Saludo */}
        <div className="sidebar-header">
          <svg className="sidebar-user-icon" viewBox="0 0 24 24" fill="currentColor">
            <path d="M12 12c2.7 0 5-2.3 5-5s-2.3-5-5-5-5 2.3-5 5 2.3 5 5 5zm0 2c-3.3 0-10 1.7-10 5v2h20v-2c0-3.3-6.7-5-10-5z" />
          </svg>
          <span className="sidebar-greeting">Hola, admin</span>
        </div>

        {/* Menu Items */}
        <nav className="sidebar-nav">
          {menuItems.map((item, index) => (
            <button
              key={index}
              className="sidebar-item"
              onClick={() => handleNavigate(item.path)}
            >
              <div className="sidebar-item-icon">{item.icon}</div>
              <span>{item.label}</span>
            </button>
          ))}

          {/* Separador */}
          <div className="sidebar-divider" />

          {/* Salir */}
          <button className="sidebar-item sidebar-logout" onClick={onLogout}>
            <div className="sidebar-item-icon">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                <path d="M18.36 6.64a9 9 0 11-12.73 0" />
                <line x1="12" y1="2" x2="12" y2="12" />
              </svg>
            </div>
            <span>Salir</span>
          </button>
        </nav>

        {/* Logo at bottom */}
        <div className="sidebar-footer">
          <svg className="sidebar-footer-icon" viewBox="0 0 100 100" fill="none">
            <path d="M25 50 L45 30" stroke="currentColor" strokeWidth="8" strokeLinecap="round" />
            <path d="M25 50 L45 70" stroke="currentColor" strokeWidth="8" strokeLinecap="round" />
            <path d="M75 50 L55 30" stroke="currentColor" strokeWidth="8" strokeLinecap="round" />
            <path d="M75 50 L55 70" stroke="currentColor" strokeWidth="8" strokeLinecap="round" />
            <circle cx="50" cy="22" r="5" fill="currentColor" />
            <circle cx="50" cy="78" r="5" fill="currentColor" />
          </svg>
          <span>CletaEats</span>
        </div>
      </aside>
    </>
  );
};

export default Sidebar;
