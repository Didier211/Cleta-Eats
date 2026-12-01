import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from 'axios';
import Sidebar from './Sidebar';
import './Reportes.css';

const Reportes = () => {
  const navigate = useNavigate();
  
  // Estados para controlar el componente
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [reporteActivo, setReporteActivo] = useState(null);
  const [datos, setDatos] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const API_BASE = 'https://backendcletaeats.onrender.com/api/reportes';

  // Cerrar sesión
  const handleLogout = () => {
    localStorage.removeItem('admin');
    navigate('/login');
  };

  // Formateador de moneda costarricense (Colón ₡)
  const formatCurrency = (amount) => {
    if (amount === null || amount === undefined) return '₡0';
    return `₡${Number(amount).toLocaleString('es-CR')}`;
  };

  // Formateador de promedios con estrella ★
  const renderAverages = (rating) => {
    if (rating === null || rating === undefined) return 'N/A';
    const num = Number(rating);
    if (isNaN(num)) return rating;
    return (
      <div style={{ display: 'flex', alignItems: 'center', gap: '4px' }}>
        <span style={{ fontWeight: 'bold' }}>{num.toFixed(1)}</span>
        <span style={{ color: '#f1c40f', fontSize: '1.1rem' }}>★</span>
      </div>
    );
  };

  // Lista de reportes disponibles para los botones Pill
  const reportsList = [
    { id: 'clientes-activos', label: '1. Ver clientes activos' },
    { id: 'clientes-suspendidos', label: '2. Ver clientes suspendidos' },
    { id: 'repartidores-sin-amonestaciones', label: '3. Repartidores con 0 amonestaciones' },
    { id: 'restaurantes', label: '4. Restaurantes' },
    { id: 'restaurantes-mas-pedidos', label: '5. Restaurantes con MÁS pedidos' },
    { id: 'restaurantes-menos-pedidos', label: '6. Restaurantes con MENOS pedidos' },
    { id: 'monto-por-restaurante', label: '7. Monto vendido por cada restaurante' },
    { id: 'monto-total-restaurantes', label: '8. Monto vendido por todos los restaurantes' },
    { id: 'quejas-por-repartidor', label: '9. Listado de quejas por cada repartidor' },
    { id: 'pedidos-por-cliente', label: '10. Listado de pedidos por cada cliente' },
    { id: 'cliente-mas-pedidos', label: '11. Cliente con MÁS pedidos' },
    { id: 'hora-pico', label: '12. Hora con MÁS pedidos' }
  ];

  // Configuración declarativa para renderizar dinámicamente las columnas y filas de cada reporte
  const REPORT_CONFIG = {
    'clientes-activos': {
      title: 'Clientes Activos en el Sistema',
      headers: ['Cédula', 'Nombre', 'Correo electrónico', 'Teléfono'],
      renderRow: (row) => (
        <>
          <td>{row.cedula || 'N/A'}</td>
          <td style={{ fontWeight: 'bold' }}>{row.nombre || 'N/A'}</td>
          <td>{row.correoElectronico || 'N/A'}</td>
          <td>{row.numeroCelular || 'N/A'}</td>
        </>
      )
    },
    'clientes-suspendidos': {
      title: 'Clientes Suspendidos en el Sistema',
      headers: ['Cédula', 'Nombre', 'Correo electrónico', 'Teléfono', 'Estado'],
      renderRow: (row) => (
        <>
          <td>{row.cedula || 'N/A'}</td>
          <td style={{ fontWeight: 'bold' }}>{row.nombre || 'N/A'}</td>
          <td>{row.correoElectronico || 'N/A'}</td>
          <td>{row.numeroCelular || 'N/A'}</td>
          <td>
            <span className={`report-badge ${row.estado?.toLowerCase()}`}>
              {row.estado || 'N/A'}
            </span>
          </td>
        </>
      )
    },
    'repartidores-sin-amonestaciones': {
      title: 'Repartidores sin Amonestaciones (0)',
      headers: ['Cédula', 'Nombre', 'Correo electrónico', 'Amonestaciones'],
      renderRow: (row) => (
        <>
          <td>{row.cedula || 'N/A'}</td>
          <td style={{ fontWeight: 'bold' }}>{row.nombre || 'N/A'}</td>
          <td>{row.correoElectronico || 'N/A'}</td>
          <td style={{ color: '#2ecc71', fontWeight: 'bold' }}>{row.numeroAmonestaciones ?? '0'}</td>
        </>
      )
    },
    'restaurantes': {
      title: 'Listado General de Restaurantes',
      headers: ['ID', 'Nombre', 'Tipo de comida', 'Dirección'],
      renderRow: (row) => (
        <>
          <td>#{row.id || 'N/A'}</td>
          <td style={{ fontWeight: 'bold' }}>{row.nombre || 'N/A'}</td>
          <td>
            <span className="report-badge" style={{ backgroundColor: '#444', color: '#fff' }}>
              {row.tipoComida || 'N/A'}
            </span>
          </td>
          <td>{row.direccion || 'N/A'}</td>
        </>
      )
    },
    'restaurantes-mas-pedidos': {
      title: 'Restaurantes con Mayor Volumen de Pedidos',
      headers: ['Restaurante', 'Total de Pedidos'],
      renderRow: (row) => (
        <>
          <td style={{ fontWeight: 'bold' }}>{row.nombreRestaurante || row.Restaurante?.nombre || 'N/A'}</td>
          <td style={{ color: '#aacc00', fontWeight: 'bold' }}>{row.totalPedidos ?? 0} pedidos</td>
        </>
      )
    },
    'restaurantes-menos-pedidos': {
      title: 'Restaurantes con Menor Volumen de Pedidos',
      headers: ['Restaurante', 'Total de Pedidos'],
      renderRow: (row) => (
        <>
          <td style={{ fontWeight: 'bold' }}>{row.nombreRestaurante || row.Restaurante?.nombre || 'N/A'}</td>
          <td style={{ color: '#e74c3c', fontWeight: 'bold' }}>{row.totalPedidos ?? 0} pedidos</td>
        </>
      )
    },
    'monto-por-restaurante': {
      title: 'Monto Total Vendido por cada Restaurante',
      headers: ['Restaurante', 'Total Vendido (₡)'],
      renderRow: (row) => (
        <>
          <td style={{ fontWeight: 'bold' }}>{row.nombreRestaurante || 'N/A'}</td>
          <td style={{ fontWeight: 'bold', color: '#aacc00', fontSize: '1.05rem' }}>{formatCurrency(row.totalVendido)}</td>
        </>
      )
    },
    'monto-total-restaurantes': {
      title: 'Monto Total Vendido (Ingreso Global)',
      headers: ['Total General Facturado (₡)'],
      renderRow: (row) => (
        <>
          <td style={{ fontSize: '1.25rem', fontWeight: 'bold', color: '#aacc00', letterSpacing: '1px' }}>
            {formatCurrency(row.totalGeneral)}
          </td>
        </>
      )
    },
    'quejas-por-repartidor': {
      title: 'Métricas de Quejas y Calificación por Repartidor',
      headers: ['Repartidor', 'Total Quejas', 'Prom. Amabilidad', 'Prom. Tiempo Resp.', 'Prom. Presentación'],
      renderRow: (row) => (
        <>
          <td style={{ fontWeight: 'bold' }}>{row.nombreRepartidor || 'N/A'}</td>
          <td style={{ fontWeight: '600' }}>{row.totalQuejas ?? 0} quejas</td>
          <td>{renderAverages(row.promedioAmabilidad)}</td>
          <td>{renderAverages(row.promedioTiempoRespuesta)}</td>
          <td>{renderAverages(row.promedioPresentacion)}</td>
        </>
      )
    },
    'pedidos-por-cliente': {
      title: 'Métricas de Pedidos y Gasto por Cliente',
      headers: ['Cliente', 'Total Pedidos', 'Total Gastado (₡)'],
      renderRow: (row) => (
        <>
          <td style={{ fontWeight: 'bold' }}>{row.nombreCliente || 'N/A'}</td>
          <td>{row.totalPedidos ?? 0} pedidos</td>
          <td style={{ fontWeight: 'bold', color: '#aacc00' }}>{formatCurrency(row.totalGastado)}</td>
        </>
      )
    },
    'cliente-mas-pedidos': {
      title: 'Cliente con Mayor Cantidad de Pedidos',
      headers: ['Cédula', 'Nombre', 'Total Pedidos Realizados'],
      renderRow: (row) => (
        <>
          <td>{row.cedula || 'N/A'}</td>
          <td style={{ fontWeight: 'bold' }}>{row.nombre || 'N/A'}</td>
          <td style={{ color: '#aacc00', fontWeight: 'bold' }}>{row.totalPedidos ?? 0} pedidos</td>
        </>
      )
    },
    'hora-pico': {
      title: 'Horas del Día con Mayor Volumen de Pedidos',
      headers: ['Hora', 'Total de Pedidos'],
      renderRow: (row) => {
        const formatHour = (hourNum) => {
          if (hourNum === null || hourNum === undefined) return 'N/A';
          const hour = Number(hourNum);
          if (isNaN(hour)) return hourNum;
          const ampm = hour >= 12 ? 'PM' : 'AM';
          const displayHour = hour % 12 || 12;
          return `${displayHour.toString().padStart(2, '0')}:00 ${ampm}`;
        };
        return (
          <>
            <td style={{ fontWeight: 'bold', fontSize: '1.05rem', color: '#aacc00' }}>{formatHour(row.hora)}</td>
            <td style={{ fontWeight: '600' }}>{row.totalPedidos ?? 0} pedidos</td>
          </>
        );
      }
    }
  };

  // Función para realizar la petición al backend con el token
  const fetchReporte = async (tipo) => {
    setReporteActivo(tipo);
    setError(null);
    setLoading(true);
    setDatos([]);

    try {
      // Obtener el token JWT del localStorage
      const adminData = JSON.parse(localStorage.getItem('admin') || '{}');
      const token = adminData.token || '';

      const config = {
        headers: {
          'Content-Type': 'application/json'
        }
      };

      // Agregar x-admin-id para acceso a los reportes
      const adminId = adminData.id || adminData.cedula || adminData._id || adminData.idAdmin;
      if (adminId) {
        config.headers['x-admin-id'] = adminId;
      }

      if (token) {
        config.headers['Authorization'] = `Bearer ${token}`;
      }

      const response = await axios.get(`${API_BASE}/${tipo}`, config);

      if (response.data && response.data.success) {
        let resultData = response.data.data;
        if (resultData && !Array.isArray(resultData)) {
          resultData = [resultData];
        }
        setDatos(resultData || []);
      } else {
        setDatos([]);
        setError('El backend no retornó una respuesta exitosa.');
      }
    } catch (err) {
      console.error('Error al solicitar el reporte:', err);
      const errorMsg = err.response?.data?.error || err.message || 'Error al conectar con el servidor de reportes.';
      setError(errorMsg);
      setDatos([]);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="reports-container dashboard-container">
      {/* Sidebar de navegación */}
      <Sidebar
        isOpen={sidebarOpen}
        onClose={() => setSidebarOpen(false)}
        onLogout={handleLogout}
      />

      {/* Header / Barra superior */}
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

      {/* Contenido Principal */}
      <main className="reports-main">
        <div className="reports-header">
          <h1>Dashboard de Reportes</h1>
        </div>

        {/* Panel de botones Pills */}
        <section className="reports-pills-container">
          {reportsList.map((rep) => (
            <button
              key={rep.id}
              className={`report-pill-btn ${reporteActivo === rep.id ? 'active' : ''}`}
              onClick={() => fetchReporte(rep.id)}
            >
              {rep.label}
            </button>
          ))}
        </section>

        {/* Mensaje de Error */}
        {error && (
          <div className="reports-error-state">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" width="24" height="24">
              <circle cx="12" cy="12" r="10" />
              <line x1="12" y1="8" x2="12" y2="12" />
              <line x1="12" y1="16" x2="12.01" y2="16" />
            </svg>
            <span>{error}</span>
          </div>
        )}

        {/* Área de Visualización */}
        <section className="reports-content-area">
          {reporteActivo ? (
            <>
              <div className="reports-content-header">
                <h2>{REPORT_CONFIG[reporteActivo]?.title || 'Detalles del Reporte'}</h2>
                {!loading && datos.length > 0 && (
                  <span style={{ fontSize: '0.85rem', color: '#888888', fontWeight: 'bold' }}>
                    {datos.length} registro(s) encontrado(s)
                  </span>
                )}
              </div>

              {loading ? (
                /* Spinner de Carga */
                <div className="reports-loading-state">
                  <div className="reports-spinner"></div>
                  <span>Generando reporte y cargando datos...</span>
                </div>
              ) : datos.length === 0 ? (
                /* Estado vacío si el reporte no tiene datos */
                <div className="reports-empty-state">
                  <div className="reports-empty-box">
                    <svg className="reports-empty-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
                      <rect x="3" y="3" width="18" height="18" rx="2" />
                      <line x1="9" y1="9" x2="15" y2="15" />
                      <line x1="15" y1="9" x2="9" y2="15" />
                    </svg>
                    <h3 className="reports-empty-text">NO HAY REPORTE QUE MOSTRAR</h3>
                  </div>
                </div>
              ) : (
                /* Tabla de Resultados */
                <div className="reports-table-wrapper">
                  <table className="reports-table">
                    <thead>
                      <tr>
                        {REPORT_CONFIG[reporteActivo]?.headers.map((h, i) => (
                          <th key={i}>{h}</th>
                        ))}
                      </tr>
                    </thead>
                    <tbody>
                      {datos.map((row, idx) => (
                        <tr key={idx}>
                          {REPORT_CONFIG[reporteActivo]?.renderRow(row)}
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}
            </>
          ) : (
            /* Estado Inicial (Sin reporte seleccionado) */
            <div className="reports-empty-state">
              <div className="reports-empty-box">
                <svg className="reports-empty-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
                  <rect x="3" y="3" width="18" height="18" rx="2" />
                  <line x1="9" y1="9" x2="15" y2="15" />
                  <line x1="15" y1="9" x2="9" y2="15" />
                </svg>
                <h3 className="reports-empty-text">NO HAY REPORTE QUE MOSTRAR</h3>
              </div>
            </div>
          )}
        </section>
      </main>
    </div>
  );
};

export default Reportes;
