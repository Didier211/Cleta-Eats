import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import Sidebar from './Sidebar';
import { MapContainer, TileLayer, Marker, useMapEvents } from 'react-leaflet';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';
import './Dashboard.css';
import './Restaurantes.css';

// Configuración de los íconos de Leaflet
delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.7.1/images/marker-icon-2x.png',
  iconUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.7.1/images/marker-icon.png',
  shadowUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.7.1/images/marker-shadow.png',
});

const API = 'https://backendcletaeats.onrender.com/api/restaurante';

const TIPOS = ['China', 'Rapida', 'Saludable', 'Otros'];

const IconoTipo = ({ tipo }) => {
  const iconos = {
    China: (
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" width="16" height="16">
        <path d="M12 2C8 2 4 6 4 10c0 5 8 12 8 12s8-7 8-12c0-4-4-8-8-8z" />
        <circle cx="12" cy="10" r="2" />
      </svg>
    ),
    Rapida: (
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" width="16" height="16">
        <path d="M13 2L3 14h9l-1 8 10-12h-9l1-8z" />
      </svg>
    ),
    Saludable: (
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" width="16" height="16">
        <path d="M12 22s-8-4.5-8-11.8A8 8 0 0112 2a8 8 0 018 8.2c0 7.3-8 11.8-8 11.8z" />
        <path d="M9 12l2 2 4-4" />
      </svg>
    ),
    Otros: (
      <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" width="16" height="16">
        <circle cx="12" cy="12" r="10" />
        <line x1="12" y1="8" x2="12" y2="12" />
        <line x1="12" y1="16" x2="12.01" y2="16" />
      </svg>
    ),
  };
  return iconos[tipo] || iconos['Otros'];
};

const Modal = ({ children, onClose }) => (
  <div className="rest-overlay" onClick={onClose}>
    <div className="rest-modal" onClick={e => e.stopPropagation()}>
      {children}
    </div>
  </div>
);

const MapClickHandler = ({ setForm, form }) => {
  useMapEvents({
    click(e) {
      setForm({ ...form, latitud: e.latlng.lat, longitud: e.latlng.lng });
    },
  });
  return form.latitud && form.longitud ? (
    <Marker position={[form.latitud, form.longitud]} />
  ) : null;
};

const FormRestaurante = ({ inicial, onGuardar, onCancelar, titulo }) => {
  const [form, setForm] = useState(
    inicial
      ? { nombre: inicial.nombre, cedulaJuridica: inicial.cedulaJuridica, direccion: inicial.direccion, tipoComida: inicial.tipoComida, latitud: inicial.latitud || '', longitud: inicial.longitud || '' }
      : { nombre: '', cedulaJuridica: '', direccion: '', tipoComida: 'China', latitud: '', longitud: '' }
  );
  const [error, setError] = useState('');

  const handleChange = e => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = () => {
    if (!form.nombre || !form.cedulaJuridica || !form.direccion || !form.tipoComida) {
      setError('Todos los campos son obligatorios.');
      return;
    }
    setError('');
    onGuardar(form);
  };

  return (
    <div className="rest-form">
      <h2 className="rest-form-title">{titulo}</h2>
      {error && <p className="rest-error">{error}</p>}

      <div className="rest-field">
        <label>Nombre</label>
        <input name="nombre" value={form.nombre} onChange={handleChange} placeholder="Ej: KFC Heredia" />
      </div>
      <div className="rest-field">
        <label>Cédula jurídica</label>
        <input name="cedulaJuridica" value={form.cedulaJuridica} onChange={handleChange} placeholder="Ej: 3101234567" />
      </div>
      <div className="rest-field">
        <label>Dirección</label>
        <input name="direccion" value={form.direccion} onChange={handleChange} placeholder="Ej: 100m norte del parque" />
      </div>
      <div className="rest-field">
        <label>Tipo de comida</label>
        <select name="tipoComida" value={form.tipoComida} onChange={handleChange}>
          {TIPOS.map(t => <option key={t} value={t}>{t}</option>)}
        </select>
      </div>

      <div className="rest-field" style={{ marginBottom: '1rem' }}>
        <label>Ubicación (Haz clic en el mapa para fijar el restaurante)</label>
        <div style={{ height: '250px', width: '100%', borderRadius: '8px', overflow: 'hidden', border: '1px solid #ddd' }}>
          <MapContainer
            center={form.latitud && form.longitud ? [form.latitud, form.longitud] : [10.000, -84.116]}
            zoom={13}
            style={{ height: '100%', width: '100%', zIndex: 1 }}
          >
            <TileLayer
              url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
              attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
            />
            <MapClickHandler setForm={setForm} form={form} />
          </MapContainer>
        </div>
        {(form.latitud && form.longitud) ? (
          <small style={{ color: 'green', display: 'block', marginTop: '5px' }}>
            Coordenadas: {Number(form.latitud).toFixed(5)}, {Number(form.longitud).toFixed(5)}
          </small>
        ) : (
          <small style={{ color: '#666', display: 'block', marginTop: '5px' }}>
            Aún no has seleccionado una ubicación
          </small>
        )}
      </div>

      <div className="rest-form-actions">
        <button className="rest-btn-secondary" onClick={onCancelar}>Cancelar</button>
        <button className="rest-btn-primary" onClick={handleSubmit}>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" width="16" height="16">
            <path d="M19 21H5a2 2 0 01-2-2V5a2 2 0 012-2h11l5 5v11a2 2 0 01-2 2z" />
            <polyline points="17 21 17 13 7 13 7 21" />
            <polyline points="7 3 7 8 15 8" />
          </svg>
          Guardar
        </button>
      </div>
    </div>
  );
};

const Restaurantes = () => {
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const navigate = useNavigate();

  const [restaurantes, setRestaurantes] = useState([]);
  const [modal, setModal] = useState(null);
  const [seleccionado, setSeleccionado] = useState(null);
  const [confirmarEliminar, setConfirmarEliminar] = useState(null);
  const [toast, setToast] = useState(null);
  const [busqueda, setBusqueda] = useState('');

  const handleLogout = () => {
    localStorage.removeItem('admin');
    navigate('/login');
  };

  const mostrarToast = (msg, tipo = 'ok') => {
    setToast({ msg, tipo });
    setTimeout(() => setToast(null), 3000);
  };

  const cargarRestaurantes = async () => {
    try {
      const res = await fetch(`${API}`);
      const data = await res.json();
      setRestaurantes(Array.isArray(data) ? data : []);
    } catch {
      mostrarToast('Error al cargar restaurantes', 'error');
    }
  };

  useEffect(() => {
    cargarRestaurantes();
  }, []);

  const handleAgregar = async (form) => {
    try {
      const res = await fetch(`${API}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(form),
      });
      const data = await res.json();
      if (!res.ok) { mostrarToast(data.error || 'Error al agregar', 'error'); return; }
      mostrarToast('Restaurante agregado');
      setModal(null);
      cargarRestaurantes();
    } catch {
      mostrarToast('Error de conexión', 'error');
    }
  };

  const handleEditar = async (form) => {
    try {
      const res = await fetch(`${API}/${seleccionado.id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(form),
      });
      const data = await res.json();
      if (!res.ok) { mostrarToast(data.error || 'Error al editar', 'error'); return; }
      mostrarToast('Restaurante actualizado');
      setModal(null);
      setSeleccionado(null);
      cargarRestaurantes();
    } catch {
      mostrarToast('Error de conexión', 'error');
    }
  };

  const handleEliminar = async () => {
    try {
      const res = await fetch(`${API}/${confirmarEliminar.id}`, { method: 'DELETE' });
      if (!res.ok) { mostrarToast('Error al eliminar', 'error'); return; }
      mostrarToast('Restaurante eliminado');
      setConfirmarEliminar(null);
      cargarRestaurantes();
    } catch {
      mostrarToast('Error de conexión', 'error');
    }
  };

  const filtrados = restaurantes.filter(r =>
    r.nombre.toLowerCase().includes(busqueda.toLowerCase()) ||
    r.tipoComida.toLowerCase().includes(busqueda.toLowerCase())
  );

  return (
    <div className="dashboard-container">
      <Sidebar isOpen={sidebarOpen} onClose={() => setSidebarOpen(false)} onLogout={handleLogout} />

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
          <span>Restaurantes</span>
        </div>
        <button className="navbar-btn logout-btn" onClick={handleLogout} aria-label="Cerrar sesión">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
            <path d="M18.36 6.64a9 9 0 11-12.73 0" />
            <line x1="12" y1="2" x2="12" y2="12" />
          </svg>
        </button>
      </header>

      <main className="rest-main">
        <button
          className="rest-back"
          onClick={() => navigate('/dashboard')}
          title="Volver al dashboard">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" width="18" height="18">
            <polyline points="15 18 9 12 15 6" />
          </svg>
        </button>
        <div className="rest-header">
          <div className="rest-search-wrap">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" width="16" height="16" className="rest-search-icon">
              <circle cx="11" cy="11" r="8" />
              <line x1="21" y1="21" x2="16.65" y2="16.65" />
            </svg>
            <input
              className="rest-search"
              placeholder="Buscar restaurante..."
              value={busqueda}
              onChange={e => setBusqueda(e.target.value)}
            />
          </div>
          <button
            className="rest-btn-add"
            onClick={() => setModal('agregar')}
            disabled={restaurantes.length >= 7}
            title={restaurantes.length >= 7 ? 'Máximo 7 restaurantes' : 'Agregar restaurante'}
          >
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" width="20" height="20">
              <line x1="12" y1="5" x2="12" y2="19" />
              <line x1="5" y1="12" x2="19" y2="12" />
            </svg>
          </button>
        </div>

        <div className="rest-contador">
          <span>{restaurantes.length}</span> / 7 restaurantes
        </div>

        <div className="rest-lista">
          {filtrados.length === 0 && (
            <div className="rest-vacio">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round" width="40" height="40">
                <path d="M3 9l9-7 9 7v11a2 2 0 01-2 2H5a2 2 0 01-2-2z" />
                <polyline points="9 22 9 12 15 12 15 22" />
              </svg>
              <p>No hay restaurantes registrados</p>
            </div>
          )}
          {filtrados.map(r => (
            <div key={r.id} className="rest-item">
              <div className="rest-item-icon">
                <svg viewBox="0 0 64 64" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                  <path d="M8 28h48v24a4 4 0 01-4 4H12a4 4 0 01-4-4V28z" />
                  <path d="M8 28L16 8h32l8 20" />
                  <line x1="32" y1="28" x2="32" y2="56" />
                  <path d="M16 16c4-4 8 0 8 0s4-4 8 0" />
                </svg>
              </div>
              <div className="rest-item-info">
                <span className="rest-item-nombre">{r.nombre}</span>
                <span className="rest-item-dir">{r.direccion}</span>
              </div>
              <span className={`rest-badge rest-badge--${r.tipoComida.toLowerCase()}`}>
                <IconoTipo tipo={r.tipoComida} />
                {r.tipoComida}
              </span>
              <div className="rest-item-acciones">
                <button
                  className="rest-accion rest-accion--combos"
                  title="Ver combos"
                  onClick={() => navigate(`/restaurantes/${r.id}/combos`, { state: { restaurante: r } })}
                >
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" width="17" height="17">
                    <rect x="2" y="7" width="20" height="14" rx="2" />
                    <path d="M16 7V5a2 2 0 00-2-2h-4a2 2 0 00-2 2v2" />
                    <line x1="12" y1="12" x2="12" y2="16" />
                    <line x1="10" y1="14" x2="14" y2="14" />
                  </svg>
                </button>
                <button
                  className="rest-accion rest-accion--editar"
                  title="Editar"
                  onClick={() => { setSeleccionado(r); setModal('editar'); }}
                >
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" width="17" height="17">
                    <path d="M11 4H4a2 2 0 00-2 2v14a2 2 0 002 2h14a2 2 0 002-2v-7" />
                    <path d="M18.5 2.5a2.121 2.121 0 013 3L12 15l-4 1 1-4 9.5-9.5z" />
                  </svg>
                </button>
                <button
                  className="rest-accion rest-accion--eliminar"
                  title="Eliminar"
                  onClick={() => setConfirmarEliminar(r)}
                >
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" width="17" height="17">
                    <polyline points="3 6 5 6 21 6" />
                    <path d="M19 6l-1 14a2 2 0 01-2 2H8a2 2 0 01-2-2L5 6" />
                    <path d="M10 11v6" />
                    <path d="M14 11v6" />
                    <path d="M9 6V4a1 1 0 011-1h4a1 1 0 011 1v2" />
                  </svg>
                </button>
              </div>
            </div>
          ))}
        </div>
      </main>

      {modal === 'agregar' && (
        <Modal onClose={() => setModal(null)}>
          <FormRestaurante
            titulo="Nuevo restaurante"
            onGuardar={handleAgregar}
            onCancelar={() => setModal(null)}
          />
        </Modal>
      )}

      {modal === 'editar' && seleccionado && (
        <Modal onClose={() => { setModal(null); setSeleccionado(null); }}>
          <FormRestaurante
            titulo="Editar restaurante"
            inicial={seleccionado}
            onGuardar={handleEditar}
            onCancelar={() => { setModal(null); setSeleccionado(null); }}
          />
        </Modal>
      )}

      {confirmarEliminar && (
        <Modal onClose={() => setConfirmarEliminar(null)}>
          <div className="rest-confirm">
            <div className="rest-confirm-icon">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" width="32" height="32">
                <path d="M10.29 3.86L1.82 18a2 2 0 001.71 3h16.94a2 2 0 001.71-3L13.71 3.86a2 2 0 00-3.42 0z" />
                <line x1="12" y1="9" x2="12" y2="13" />
                <line x1="12" y1="17" x2="12.01" y2="17" />
              </svg>
            </div>
            <p className="rest-confirm-msg">¿Eliminar <strong>{confirmarEliminar.nombre}</strong>?</p>
            <p className="rest-confirm-sub">Esta acción eliminará también todos sus combos.</p>
            <div className="rest-form-actions">
              <button className="rest-btn-secondary" onClick={() => setConfirmarEliminar(null)}>Cancelar</button>
              <button className="rest-btn-danger" onClick={handleEliminar}>Eliminar</button>
            </div>
          </div>
        </Modal>
      )}

      {toast && (
        <div className={`rest-toast rest-toast--${toast.tipo}`}>
          {toast.msg}
        </div>
      )}
    </div>
  );
};

export default Restaurantes;