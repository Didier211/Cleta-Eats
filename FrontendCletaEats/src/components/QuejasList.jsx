import React, { useState, useEffect } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import axios from 'axios';
import Sidebar from './Sidebar';
import './ListViews.css';

const QuejasList = () => {
  const [quejas, setQuejas] = useState([]);
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const navigate = useNavigate();
  const { idRepartidor } = useParams();
  const API_URL = 'https://backendcletaeats.onrender.com/api/queja';

  useEffect(() => {
    fetchQuejas();
  }, []);

  const fetchQuejas = async () => {
    try {
      setLoading(true);
      const response = await axios.get(API_URL);
      let data = response.data;
      if (idRepartidor) {
        data = data.filter(q => q.idRepartidor == idRepartidor);
      }
      setQuejas(data);
    } catch (err) {
      setError(err.message || 'Error al obtener quejas');
    } finally {
      setLoading(false);
    }
  };

  const handleLogout = () => {
    localStorage.removeItem('admin');
    navigate('/login');
  };

  const formatDate = (dateString) => {
    if (!dateString) return 'N/A';
    const date = new Date(dateString);
    if (isNaN(date.getTime())) return 'Fecha inválida';
    return date.toLocaleDateString('es-ES', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  };

  const renderStars = (rating) => {
    if (!rating) return 'N/A';
    return '★'.repeat(rating) + '☆'.repeat(5 - rating);
  };

  return (
    <div className="list-container dashboard-container">
      <Sidebar
        isOpen={sidebarOpen}
        onClose={() => setSidebarOpen(false)}
        onLogout={handleLogout}
      />

      <header className="dashboard-navbar">
        <button className="navbar-btn hamburger-btn" onClick={() => setSidebarOpen(true)}>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round">
            <line x1="3" y1="6" x2="21" y2="6" />
            <line x1="3" y1="12" x2="21" y2="12" />
            <line x1="3" y1="18" x2="21" y2="18" />
          </svg>
        </button>

        <div className="navbar-logo" onClick={() => navigate('/dashboard')} style={{ cursor: 'pointer' }}>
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

        <button className="navbar-btn logout-btn" onClick={handleLogout}>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
            <path d="M18.36 6.64a9 9 0 11-12.73 0" />
            <line x1="12" y1="2" x2="12" y2="12" />
          </svg>
        </button>
      </header>

      <main className="list-main">
        <div className="list-header">
          <h1>Gestión de Quejas</h1>
          <button className="btn-icon-header" onClick={() => navigate(-1)} title="Volver">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" width="20" height="20">
              <line x1="19" y1="12" x2="5" y2="12" />
              <polyline points="12 19 5 12 12 5" />
            </svg>
          </button>
        </div>

        {loading ? (
          <div className="empty-state">
            <p>Cargando quejas...</p>
          </div>
        ) : error ? (
          <div className="empty-state">
            <p className="error-message">Error: {error}</p>
            <button className="btn-save" onClick={fetchQuejas} style={{ marginTop: '1rem' }}>Reintentar</button>
          </div>
        ) : quejas.length === 0 ? (
          <div className="empty-state">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
              <line x1="12" y1="8" x2="12" y2="12" />
              <line x1="12" y1="16" x2="12.01" y2="16" />
            </svg>
            <p>No hay quejas registradas en el sistema.</p>
          </div>
        ) : (
          <div className="table-wrapper">
            <table className="data-table">
              <thead>
                <tr>
                  <th>ID Queja</th>
                  <th>Cliente</th>
                  <th>Repartidor</th>
                  <th>Pedido</th>
                  <th>Amabilidad</th>
                  <th>Tiempo Resp.</th>
                  <th>Presentación</th>
                  <th>Descripción</th>
                  <th>Fecha</th>
                </tr>
              </thead>
              <tbody>
                {quejas.map(queja => (
                  <tr key={queja.id}>
                    <td>#{queja.id}</td>
                    <td>{queja.Cliente?.nombre || 'N/A'}</td>
                    <td>{queja.Repartidor?.nombre || 'N/A'}</td>
                    <td>#{queja.Pedido?.id || 'N/A'}</td>
                    <td style={{ color: '#f1c40f', fontSize: '1.2rem', letterSpacing: '2px' }}>{renderStars(queja.amabilidad)}</td>
                    <td style={{ color: '#f1c40f', fontSize: '1.2rem', letterSpacing: '2px' }}>{renderStars(queja.tiempoRespuesta)}</td>
                    <td style={{ color: '#f1c40f', fontSize: '1.2rem', letterSpacing: '2px' }}>{renderStars(queja.presentacion)}</td>
                    <td style={{ maxWidth: '200px', whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }} title={queja.descripcion}>
                      {queja.descripcion || 'Sin descripción'}
                    </td>
                    <td>{formatDate(queja.fecha)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </main>
    </div>
  );
};

export default QuejasList;
