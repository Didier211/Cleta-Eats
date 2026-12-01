import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import Sidebar from './Sidebar';
import './ListViews.css';

const ClienteList = () => {
  const [clientes, setClientes] = useState([]);
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  
  // Modal states
  const [isEditModalOpen, setIsEditModalOpen] = useState(false);
  const [selectedCliente, setSelectedCliente] = useState(null);
  const [formData, setFormData] = useState({
    nombre: '',
    direccionExacta: '',
    numeroTarjeta: '',
    numeroCelular: '',
    estado: 'activo'
  });

  const navigate = useNavigate();
  const API_URL = 'https://backendcletaeats.onrender.com/api/cliente';

  useEffect(() => {
    fetchClientes();
  }, []);

  const fetchClientes = async () => {
    try {
      setLoading(true);
      const response = await fetch(API_URL);
      if (!response.ok) throw new Error('Error al obtener clientes');
      const data = await response.json();
      setClientes(data);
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
    if (window.confirm('¿Estás seguro de que deseas eliminar este cliente? Esta acción no se puede deshacer.')) {
      try {
        const response = await fetch(`${API_URL}/${id}`, { method: 'DELETE' });
        if (!response.ok) throw new Error('Error al eliminar cliente');
        // Update state to remove deleted client
        setClientes(clientes.filter(c => c.id !== id));
      } catch (err) {
        alert(err.message);
      }
    }
  };

  const openEditModal = (cliente) => {
    setSelectedCliente(cliente);
    setFormData({
      nombre: cliente.nombre || '',
      direccionExacta: cliente.direccionExacta || '',
      numeroTarjeta: cliente.numeroTarjeta || '',
      numeroCelular: cliente.numeroCelular || '',
      estado: cliente.estado || 'activo'
    });
    setIsEditModalOpen(true);
  };

  const closeEditModal = () => {
    setIsEditModalOpen(false);
    setSelectedCliente(null);
  };

  const handleFormChange = (e) => {
    const { name, value } = e.target;
    setFormData({ ...formData, [name]: value });
  };

  const handleUpdate = async (e) => {
    e.preventDefault();
    try {
      const response = await fetch(`${API_URL}/${selectedCliente.id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(formData)
      });
      if (!response.ok) throw new Error('Error al actualizar cliente');
      
      // Update local state
      const updatedCliente = await response.json();
      setClientes(clientes.map(c => c.id === selectedCliente.id ? { ...c, ...formData } : c));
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

      {/* Top Navbar */}
      <header className="dashboard-navbar">
        <button className="navbar-btn hamburger-btn" onClick={() => setSidebarOpen(true)} aria-label="Abrir menú">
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

        <button className="navbar-btn logout-btn" onClick={handleLogout} aria-label="Cerrar sesión">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
            <path d="M18.36 6.64a9 9 0 11-12.73 0" />
            <line x1="12" y1="2" x2="12" y2="12" />
          </svg>
        </button>
      </header>

      <main className="list-main">
        <div className="list-header">
          <h1>Gestión de Clientes</h1>
        </div>

        {loading ? (
          <div className="empty-state">
            <p>Cargando clientes...</p>
          </div>
        ) : error ? (
          <div className="empty-state">
            <p className="error-message">Error: {error}</p>
            <button className="btn-save" onClick={fetchClientes} style={{marginTop: '1rem'}}>Reintentar</button>
          </div>
        ) : clientes.length === 0 ? (
          <div className="empty-state">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
              <path d="M17 21v-2a4 4 0 00-4-4H5a4 4 0 00-4 4v2" />
              <circle cx="9" cy="7" r="4" />
              <path d="M23 21v-2a4 4 0 00-3-3.87" />
              <path d="M16 3.13a4 4 0 010 7.75" />
            </svg>
            <p>No hay clientes registrados en el sistema.</p>
          </div>
        ) : (
          <div className="table-wrapper">
            <table className="data-table">
              <thead>
                <tr>
                  <th>Cédula</th>
                  <th>Nombre</th>
                  <th>Correo</th>
                  <th>Teléfono</th>
                  <th>Estado</th>
                  <th>Acciones</th>
                </tr>
              </thead>
              <tbody>
                {clientes.map(cliente => (
                  <tr key={cliente.id}>
                    <td>{cliente.cedula}</td>
                    <td>{cliente.nombre}</td>
                    <td>{cliente.correoElectronico}</td>
                    <td>{cliente.numeroCelular || 'N/A'}</td>
                    <td>
                      <span className={`status-badge ${cliente.estado}`}>
                        {cliente.estado}
                      </span>
                    </td>
                    <td>
                      <div className="actions-cell">
                        <button className="action-btn edit" onClick={() => openEditModal(cliente)} title="Editar">
                          <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                            <path d="M11 4H4a2 2 0 00-2 2v14a2 2 0 002 2h14a2 2 0 002-2v-7" />
                            <path d="M18.5 2.5a2.121 2.121 0 013 3L12 15l-4 1 1-4 9.5-9.5z" />
                          </svg>
                        </button>
                        <button className="action-btn delete" onClick={() => handleDelete(cliente.id)} title="Eliminar">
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
        <div className="modal-content">
          <div className="modal-header">
            <h2>Editar Cliente</h2>
            <button className="close-modal-btn" onClick={closeEditModal}>
              <svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                <line x1="18" y1="6" x2="6" y2="18" />
                <line x1="6" y1="6" x2="18" y2="18" />
              </svg>
            </button>
          </div>
          <form onSubmit={handleUpdate}>
            <div className="form-group">
              <label htmlFor="nombre">Nombre Completo</label>
              <input 
                type="text" 
                id="nombre" 
                name="nombre" 
                value={formData.nombre} 
                onChange={handleFormChange} 
                required 
              />
            </div>
            <div className="form-group">
              <label htmlFor="direccionExacta">Dirección Exacta</label>
              <input 
                type="text" 
                id="direccionExacta" 
                name="direccionExacta" 
                value={formData.direccionExacta} 
                onChange={handleFormChange} 
              />
            </div>
            <div className="form-group">
              <label htmlFor="numeroCelular">Número de Celular</label>
              <input 
                type="text" 
                id="numeroCelular" 
                name="numeroCelular" 
                value={formData.numeroCelular} 
                onChange={handleFormChange} 
              />
            </div>
            <div className="form-group">
              <label htmlFor="numeroTarjeta">Número de Tarjeta</label>
              <input 
                type="text" 
                id="numeroTarjeta" 
                name="numeroTarjeta" 
                value={formData.numeroTarjeta} 
                onChange={handleFormChange} 
              />
            </div>
            <div className="form-group">
              <label htmlFor="estado">Estado</label>
              <select 
                id="estado" 
                name="estado" 
                value={formData.estado} 
                onChange={handleFormChange}
              >
                <option value="activo">Activo</option>
                <option value="suspendido">Suspendido</option>
              </select>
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

export default ClienteList;
