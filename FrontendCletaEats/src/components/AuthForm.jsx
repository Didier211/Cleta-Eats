import React, { useState } from 'react';
import { Link } from 'react-router-dom';
import './AuthForm.css';

/**
 * AuthForm - Componente reutilizable para Login y Registro del Admin.
 * 
 * Props:
 * - mode: 'login' | 'register'
 * - onSubmit: función async que recibe { correoElectronico, contrasena }
 * - successMessage: mensaje de éxito opcional (ej: "¡Cuenta creada!")
 */
const AuthForm = ({ mode, onSubmit, successMessage }) => {
  const [correoElectronico, setCorreoElectronico] = useState('');
  const [contrasena, setContrasena] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    // ---- VALIDACIONES DEL FRONTEND ----

    // 1. Campos vacíos
    if (!correoElectronico.trim() || !contrasena.trim()) {
      setError('Todos los campos son obligatorios');
      return;
    }

    // 2. Formato de correo
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(correoElectronico.trim())) {
      setError('El formato del correo electrónico no es válido');
      return;
    }

    // 3. Longitud mínima de contraseña
    if (contrasena.length < 4) {
      setError('La contraseña debe tener al menos 4 caracteres');
      return;
    }

    // ---- ENVIAR AL BACKEND ----
    setLoading(true);
    try {
      await onSubmit({
        correoElectronico: correoElectronico.trim(),
        contrasena
      });
    } catch (err) {
      // El error del backend llega aquí
      setError(err.message || 'Ocurrió un error inesperado');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-card">
      {/* Ícono de usuario */}
      <svg className="auth-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round">
        <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2" />
        <circle cx="12" cy="7" r="4" />
      </svg>

      <form className="auth-form" onSubmit={handleSubmit} noValidate>
        {/* Campo: Correo Electrónico */}
        <div className="auth-field">
          <label className="auth-label" htmlFor="correoElectronico">
            Correo electrónico
          </label>
          <input
            id="correoElectronico"
            className={`auth-input ${error && !correoElectronico.trim() ? 'input-error' : ''}`}
            type="email"
            value={correoElectronico}
            onChange={(e) => { setCorreoElectronico(e.target.value); setError(''); }}
            placeholder="admin@cletaeats.com"
            autoComplete="email"
          />
        </div>

        {/* Campo: Contraseña */}
        <div className="auth-field">
          <label className="auth-label" htmlFor="contrasena">
            Contraseña
          </label>
          <input
            id="contrasena"
            className={`auth-input ${error && !contrasena.trim() ? 'input-error' : ''}`}
            type="password"
            value={contrasena}
            onChange={(e) => { setContrasena(e.target.value); setError(''); }}
            placeholder="••••••••"
            autoComplete={mode === 'login' ? 'current-password' : 'new-password'}
          />
        </div>

        {/* Mensaje de error */}
        {error && <div className="auth-error">{error}</div>}

        {/* Mensaje de éxito */}
        {successMessage && <div className="auth-success">{successMessage}</div>}

        {/* Botón de envío */}
        {mode === 'login' ? (
          <button type="submit" className="auth-submit" disabled={loading}>
            {loading ? 'Ingresando...' : (
              <svg className="auth-submit-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                <path d="M5 12h14" />
                <path d="M12 5l7 7-7 7" />
              </svg>
            )}
          </button>
        ) : (
          <button type="submit" className="auth-submit" disabled={loading}>
            {loading ? 'Registrando...' : 'Registrarse'}
          </button>
        )}

        <div style={{ display: 'flex', justifyContent: 'center', marginTop: '10px' }}>
          <Link to="/" className="auth-back-btn">Volver al inicio</Link>
        </div>
      </form>
    </div>
  );
};

export default AuthForm;
