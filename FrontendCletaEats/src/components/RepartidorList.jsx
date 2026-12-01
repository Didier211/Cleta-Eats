import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import Sidebar from './Sidebar';
import './ListViews.css';

const RepartidorList = () => {
  const [repartidores, setRepartidores] = useState([]);
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  // Modal states
  const [isEditModalOpen, setIsEditModalOpen] = useState(false);
  const [selectedRepartidor, setSelectedRepartidor] = useState(null);
  const [formData, setFormData] = useState({
    nombre: '',
    direccionExacta: '',
    numeroCelular: '',
    numeroTarjeta: '',
    estado: 'disponible',
    distanciaPedido: '',
    kmRecorridosDiarios: '',
    costoKmHabil: 1000,
    costoKmFeriado: 1500,
    numeroAmonestaciones: 0
  });

  const navigate = useNavigate();
  const API_URL = 'https://backendcletaeats.onrender.com/api/repartidor';

  useEffect(() => {
    fetchRepartidores();
  }, []);

  const fetchRepartidores = async () => {
    try {
      setLoading(true);
      const response = await fetch(API_URL);
      if (!response.ok) throw new Error('Error al obtener repartidores');
      const data = await response.json();
      setRepartidores(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleLogout = () => {
    localStorage.removeItem('admin');
    navigate('/login');
  };

  const handleDelete = async (id) => {
    if (window.confirm('¿Estás seguro de que deseas eliminar este repartidor? Esta acción no se puede deshacer.')) {
      try {
        const response = await fetch(`${API_URL}/${id}`, { method: 'DELETE' });
        if (!response.ok) throw new Error('Error al eliminar repartidor');
        // Update state
        setRepartidores(repartidores.filter(r => r.id !== id));
      } catch (err) {
        alert(err.message);
      }
    }
  };

  const openEditModal = (repartidor) => {
    setSelectedRepartidor(repartidor);
    setFormData({
      nombre: repartidor.nombre || '',
      direccionExacta: repartidor.direccionExacta || '',
      numeroCelular: repartidor.numeroCelular || '',
      numeroTarjeta: repartidor.numeroTarjeta || '',
      estado: repartidor.estado || 'disponible',
      distanciaPedido: repartidor.distanciaPedido || '',
      kmRecorridosDiarios: repartidor.kmRecorridosDiarios || '',
      costoKmHabil: repartidor.costoKmHabil || 1000,
      costoKmFeriado: repartidor.costoKmFeriado || 1500,
      numeroAmonestaciones: repartidor.numeroAmonestaciones || 0
    });
    setIsEditModalOpen(true);
  };

  const closeEditModal = () => {
    setIsEditModalOpen(false);
    setSelectedRepartidor(null);
  };

  const handleFormChange = (e) => {
    const { name, value } = e.target;
    setFormData({ ...formData, [name]: value });
  };

  const handleUpdate = async (e) => {
    e.preventDefault();
    try {
      const response = await fetch(`${API_URL}/${selectedRepartidor.id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(formData)
      });
      if (!response.ok) throw new Error('Error al actualizar repartidor');

      const updatedData = await response.json();
      setRepartidores(repartidores.map(r => r.id === selectedRepartidor.id ? { ...r, ...formData } : r));
      closeEditModal();
    } catch (err) {
      alert(err.message);
    }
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
          <h1>Gestión de Repartidores</h1>
        </div>

        {loading ? (
          <div className="empty-state">
            <p>Cargando repartidores...</p>
          </div>
        ) : error ? (
          <div className="empty-state">
            <p className="error-message">Error: {error}</p>
            <button className="btn-save" onClick={fetchRepartidores} style={{ marginTop: '1rem' }}>Reintentar</button>
          </div>
        ) : repartidores.length === 0 ? (
          <div className="empty-state">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <rect x="1" y="6" width="13" height="10" rx="1" />
              <path d="M14 9h4l3 3v4h-7V9z" />
              <circle cx="6" cy="18" r="2" />
              <circle cx="18" cy="18" r="2" />
            </svg>
            <p>No hay repartidores registrados en el sistema.</p>
          </div>
        ) : (
          <div className="table-wrapper">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Cédula</th>
                  <th>Nombre</th>
                  <th>Teléfono</th>
                  <th>Amonest.</th>
                  <th>Estado</th>
                  <th>Acciones</th>
                </tr>
              </thead>
              <tbody>
                {repartidores.map(repartidor => (
                  <tr key={repartidor.id}>
                    <td>{repartidor.cedula}</td>
                    <td>{repartidor.nombre}</td>
                    <td>{repartidor.numeroCelular || 'N/A'}</td>
                    <td>
                      <span style={{ color: repartidor.numeroAmonestaciones >= 3 ? '#ff4757' : 'inherit', fontWeight: 'bold' }}>
                        {repartidor.numeroAmonestaciones || 0} / 4
                      </span>
                    </td>
                    <td>
                      <span className={`status-badge ${repartidor.estado}`}>
                        {repartidor.estado}
                      </span>
                    </td>
                    <td>
                      <div className="actions-cell">
                        <button className="action-btn" onClick={() => navigate(`/pedidos/${repartidor.id}`)} title="Ver pedidos" style={{ color: '#0984e3' }}>                          <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                          <path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z" />
                          <polyline points="3.27 6.96 12 12.01 20.73 6.96" />
                          <line x1="12" y1="22.08" x2="12" y2="12" />
                        </svg>
                        </button>
                        <button className="action-btn" onClick={() => navigate(`/quejas/${repartidor.id}`)} title="Ver quejas" style={{ color: '#fdcb6e' }}>                          <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                          <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z" />
                          <line x1="12" y1="8" x2="12" y2="12" />
                          <line x1="12" y1="16" x2="12.01" y2="16" />
                        </svg>
                        </button>
                        <button className="action-btn edit" onClick={() => openEditModal(repartidor)} title="Editar">
                          <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                            <path d="M11 4H4a2 2 0 00-2 2v14a2 2 0 002 2h14a2 2 0 002-2v-7" />
                            <path d="M18.5 2.5a2.121 2.121 0 013 3L12 15l-4 1 1-4 9.5-9.5z" />
                          </svg>
                        </button>
                        <button className="action-btn delete" onClick={() => handleDelete(repartidor.id)} title="Eliminar">
                          <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                            <polyline points="3 6 5 6 21 6" />
                            <path d="M19 6v14a2 2 0 01-2 2H7a2 2 0 01-2-2V6m3 0V4a2 2 0 012-2h4a2 2 0 012 2v2" />
                            <line x1="10" y1="11" x2="10" y2="17" />
                            <line x1="14" y1="11" x2="14" y2="17" />
                          </svg>
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </main>

      {/* Edit Modal */}
      <div className={`modal-overlay ${isEditModalOpen ? 'active' : ''}`}>
        <div className="modal-content" style={{ maxHeight: '90vh', overflowY: 'auto' }}>
          <div className="modal-header">
            <h2>Editar Repartidor</h2>
            <button className="close-modal-btn" onClick={closeEditModal}>
              <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                <line x1="18" y1="6" x2="6" y2="18" />
                <line x1="6" y1="6" x2="18" y2="18" />
              </svg>
            </button>
          </div>
          <form onSubmit={handleUpdate}>
            <div className="form-group">
              <label>Nombre Completo</label>
              <input type="text" name="nombre" value={formData.nombre} onChange={handleFormChange} required />
            </div>
            <div className="form-group">
              <label>Dirección</label>
              <input type="text" name="direccionExacta" value={formData.direccionExacta} onChange={handleFormChange} />
            </div>
            <div className="form-group">
              <label>Número de Celular</label>
              <input type="text" name="numeroCelular" value={formData.numeroCelular} onChange={handleFormChange} />
            </div>
            <div className="form-group">
              <label>Estado</label>
              <select name="estado" value={formData.estado} onChange={handleFormChange}>
                <option value="disponible">Disponible</option>
                <option value="ocupado">Ocupado</option>
              </select>
            </div>
            <div style={{ display: 'flex', gap: '1rem' }}>
              <div className="form-group" style={{ flex: 1 }}>
                <label>Amonestaciones (0-4)</label>
                <input type="number" min="0" max="4" name="numeroAmonestaciones" value={formData.numeroAmonestaciones} onChange={handleFormChange} />
              </div>
              <div className="form-group" style={{ flex: 1 }}>
                <label>Km Diarios</label>
                <input type="number" step="0.1" name="kmRecorridosDiarios" value={formData.kmRecorridosDiarios} onChange={handleFormChange} />
              </div>
            </div>
            <div className="modal-actions">
              <button type="button" className="btn-cancel" onClick={closeEditModal}>Cancelar</button>
              <button type="submit" className="btn-save">Guardar Cambios</button>
            </div>
          </form>
        </div>
      </div>
    </div>
  );
};

export default RepartidorList;
