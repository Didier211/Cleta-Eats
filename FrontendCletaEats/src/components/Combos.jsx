import React, { useState, useEffect } from 'react';
import { useNavigate, useParams, useLocation } from 'react-router-dom';
import Sidebar from './Sidebar';
import './Dashboard.css';
import './Combos.css';

const API = 'https://backendcletaeats.onrender.com/api/combo';

const PRECIOS_COMBOS = { 1: 4000, 2: 5000, 3: 6000, 4: 7000, 5: 8000, 6: 9000, 7: 10000, 8: 11000, 9: 12000 };

const Modal = ({ children, onClose }) => (
    <div className="combo-overlay" onClick={onClose}>
        <div className="combo-modal" onClick={e => e.stopPropagation()}>
            {children}
        </div>
    </div>
);
const CLOUD_NAME = "deu1u18aq";

const UPLOAD_PRESET = "cletaeats_combos"; // ✅ ESTE ES EL TUYO REAL

const FormCombo = ({ inicial, ocupados, onGuardar, onCancelar, titulo, idRestaurante }) => {

    const esEditar = !!inicial;

    const [form, setForm] = useState(

        inicial

            ? { numeroCombo: inicial.numeroCombo, descripcion: inicial.descripcion, urlImagen: inicial.urlImagen || '' }

            : { numeroCombo: '', descripcion: '', urlImagen: '' }

    );

    const [error, setError] = useState('');

    const [subiendo, setSubiendo] = useState(false);

    const handleChange = e => setForm({ ...form, [e.target.name]: e.target.value });

    const numerosDisponibles = Array.from({ length: 9 }, (_, i) => i + 1).filter(n => {

        if (esEditar && n === Number(inicial.numeroCombo)) return true;

        return !ocupados.includes(n);

    });

    // SUBIDA REAL A CLOUDINARY

    const handleImageUpload = async (file) => {

        if (!file) return;

        setSubiendo(true);

        setError('');

        const data = new FormData();

        data.append("file", file);

        data.append("upload_preset", UPLOAD_PRESET);

        try {

            const res = await fetch(`https://api.cloudinary.com/v1_1/${CLOUD_NAME}/image/upload`, {

                method: "POST",

                body: data,

            });

            const result = await res.json();

            if (!res.ok) {

                console.error(result);

                throw new Error("Error en Cloudinary");

            }

            // GUARDA LA URL

            setForm(prev => ({

                ...prev,

                urlImagen: result.secure_url

            }));

        } catch (err) {

            console.error(err);

            setError("No se pudo subir la imagen");

        } finally {

            setSubiendo(false);

        }

    };

    const handleSubmit = () => {

        if (!form.numeroCombo || !form.descripcion) {

            setError('Número de combo y descripción son obligatorios.');

            return;

        }

        setError('');

        onGuardar({ ...form, numeroCombo: Number(form.numeroCombo), idRestaurante });

    };

    const precioActual = PRECIOS_COMBOS[Number(form.numeroCombo)];

    return (

        <div className="combo-form">

            <h2 className="combo-form-title">{titulo}</h2>

            {error && <p className="combo-error">{error}</p>}

            <div className="combo-field">

                <label>Número de combo</label>

                <div className="combo-numero-grid">

                    {Array.from({ length: 9 }, (_, i) => i + 1).map(n => {

                        const disponible = numerosDisponibles.includes(n);

                        const seleccionado = Number(form.numeroCombo) === n;

                        return (

                            <button

                                key={n}

                                type="button"

                                className={`combo-num-btn ${seleccionado ? 'combo-num-btn--activo' : ''} ${!disponible ? 'combo-num-btn--ocupado' : ''}`}

                                onClick={() => disponible && setForm({ ...form, numeroCombo: n })}

                                disabled={!disponible}

                            >

                                {n}

                            </button>

                        );

                    })}

                </div>

                {precioActual && (

                    <p className="combo-precio-hint">

                        Precio fijo: <strong>₡{precioActual.toLocaleString()}</strong>

                    </p>

                )}

            </div>

            <div className="combo-field">

                <label>Descripción</label>

                <textarea

                    name="descripcion"

                    value={form.descripcion}

                    onChange={handleChange}

                    rows={3}

                />

            </div>

            {/*  NUEVA UI DE IMAGEN */}

            <div className="combo-field">

                <label>Imagen del combo</label>

                <input

                    type="file"

                    accept="image/*"

                    onChange={(e) => handleImageUpload(e.target.files[0])}

                />

                {subiendo && (

                    <p className="combo-subiendo">Subiendo imagen...</p>

                )}

                {form.urlImagen && (

                    <div className="combo-preview">

                        <img src={form.urlImagen} alt="preview" />

                    </div>

                )}

            </div>

            <div className="combo-form-actions">

                <button className="combo-btn-secondary" onClick={onCancelar}>

                    Cancelar

                </button>

                <button

                    className="combo-btn-primary"

                    onClick={handleSubmit}

                    disabled={subiendo}

                >

                    Guardar

                </button>

            </div>

        </div>

    );

};

const Combos = () => {
    const [sidebarOpen, setSidebarOpen] = useState(false);
    const navigate = useNavigate();
    const { idRestaurante } = useParams();
    const location = useLocation();

    const restaurante = location.state?.restaurante || { nombre: 'Restaurante' };

    const [combos, setCombos] = useState([]);
    const [modal, setModal] = useState(null);
    const [seleccionado, setSeleccionado] = useState(null);
    const [confirmarEliminar, setConfirmarEliminar] = useState(null);
    const [toast, setToast] = useState(null);

    const handleLogout = () => {
        localStorage.removeItem('admin');
        navigate('/login');
    };

    const mostrarToast = (msg, tipo = 'ok') => {
        setToast({ msg, tipo });
        setTimeout(() => setToast(null), 3000);
    };

    const cargarCombos = async () => {
        try {
            const res = await fetch(`${API}/restaurante/${idRestaurante}`);
            const data = await res.json();
            setCombos(Array.isArray(data) ? data : []);
        } catch {
            mostrarToast('Error al cargar combos', 'error');
        }
    };

    useEffect(() => {
        cargarCombos();
    }, [idRestaurante]);

    const numerosOcupados = combos.map(c => Number(c.numeroCombo));

    const handleAgregar = async (form) => {
        try {
            const res = await fetch(`${API}`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(form),
            });
            const data = await res.json();
            if (!res.ok) { mostrarToast(data.error || 'Error al agregar', 'error'); return; }
            mostrarToast('Combo agregado');
            setModal(null);
            cargarCombos();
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
            mostrarToast('Combo actualizado');
            setModal(null);
            setSeleccionado(null);
            cargarCombos();
        } catch {
            mostrarToast('Error de conexión', 'error');
        }
    };

    const handleEliminar = async () => {
        try {
            const res = await fetch(`${API}/${confirmarEliminar.id}`, { method: 'DELETE' });
            if (!res.ok) { mostrarToast('Error al eliminar', 'error'); return; }
            mostrarToast('Combo eliminado');
            setConfirmarEliminar(null);
            cargarCombos();
        } catch {
            mostrarToast('Error de conexión', 'error');
        }
    };

    const combosOrdenados = [...combos].sort((a, b) => a.numeroCombo - b.numeroCombo);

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
                    <span>Combos</span>
                </div>
                <button className="navbar-btn logout-btn" onClick={handleLogout} aria-label="Cerrar sesión">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                        <path d="M18.36 6.64a9 9 0 11-12.73 0" />
                        <line x1="12" y1="2" x2="12" y2="12" />
                    </svg>
                </button>
            </header>

            <main className="combo-main">
                <div className="combo-top-actions">
                    <button
                        className="combo-btn-back-icon"
                        onClick={() => navigate('/restaurantes')}
                        title="Volver a restaurantes">
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round" width="20" height="20">
                            <polyline points="15 18 9 12 15 6" />
                        </svg>
                    </button>
                </div>

                <div className="combo-page-header">
                    <div>
                        <h1 className="combo-page-title">{restaurante.nombre}</h1>
                        <p className="combo-page-sub">Gestión de combos · {combos.length} / 9</p>
                    </div>
                    <button
                        className="combo-btn-add"
                        onClick={() => setModal('agregar')}
                        disabled={combos.length >= 9}
                        title={combos.length >= 9 ? 'Ya existen los 9 combos' : 'Agregar combo'}
                    >
                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" width="20" height="20">
                            <line x1="12" y1="5" x2="12" y2="19" />
                            <line x1="5" y1="12" x2="19" y2="12" />
                        </svg>
                    </button>
                </div>

                <div className="combo-progress-wrap">
                    <div className="combo-progress-bar">
                        <div className="combo-progress-fill" style={{ width: `${(combos.length / 9) * 100}%` }} />
                    </div>
                    <span className="combo-progress-label">{combos.length} de 9 combos</span>
                </div>

                <div className="combo-grid">
                    {combosOrdenados.length === 0 && (
                        <div className="combo-vacio">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round" width="44" height="44">
                                <rect x="2" y="7" width="20" height="14" rx="2" />
                                <path d="M16 7V5a2 2 0 00-2-2h-4a2 2 0 00-2 2v2" />
                            </svg>
                            <p>No hay combos aún</p>
                        </div>
                    )}
                    {combosOrdenados.map(combo => (
                        <div key={combo.id} className="combo-card">
                            <div className="combo-card-img">
                                {combo.urlImagen ? (
                                    <img src={combo.urlImagen} alt={`Combo ${combo.numeroCombo}`} />
                                ) : (
                                    <div className="combo-card-img-placeholder">
                                        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5" strokeLinecap="round" strokeLinejoin="round" width="28" height="28">
                                            <rect x="3" y="3" width="18" height="18" rx="2" />
                                            <circle cx="8.5" cy="8.5" r="1.5" />
                                            <polyline points="21 15 16 10 5 21" />
                                        </svg>
                                    </div>
                                )}
                                <span className="combo-card-numero">#{combo.numeroCombo}</span>
                            </div>

                            <div className="combo-card-body">
                                <p className="combo-card-desc">{combo.descripcion}</p>
                                <p className="combo-card-precio">₡{Number(combo.precio).toLocaleString()}</p>
                            </div>

                            <div className="combo-card-acciones">
                                <button
                                    className="combo-accion combo-accion--editar"
                                    title="Editar combo"
                                    onClick={() => { setSeleccionado(combo); setModal('editar'); }}
                                >
                                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" width="15" height="15">
                                        <path d="M11 4H4a2 2 0 00-2 2v14a2 2 0 002 2h14a2 2 0 002-2v-7" />
                                        <path d="M18.5 2.5a2.121 2.121 0 013 3L12 15l-4 1 1-4 9.5-9.5z" />
                                    </svg>
                                </button>
                                <button
                                    className="combo-accion combo-accion--eliminar"
                                    title="Eliminar combo"
                                    onClick={() => setConfirmarEliminar(combo)}
                                >
                                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" width="15" height="15">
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
                    <FormCombo
                        titulo="Nuevo combo"
                        ocupados={numerosOcupados}
                        idRestaurante={Number(idRestaurante)}
                        onGuardar={handleAgregar}
                        onCancelar={() => setModal(null)}
                    />
                </Modal>
            )}

            {modal === 'editar' && seleccionado && (
                <Modal onClose={() => { setModal(null); setSeleccionado(null); }}>
                    <FormCombo
                        titulo="Editar combo"
                        inicial={seleccionado}
                        ocupados={numerosOcupados}
                        idRestaurante={Number(idRestaurante)}
                        onGuardar={handleEditar}
                        onCancelar={() => { setModal(null); setSeleccionado(null); }}
                    />
                </Modal>
            )}

            {confirmarEliminar && (
                <Modal onClose={() => setConfirmarEliminar(null)}>
                    <div className="combo-confirm">
                        <div className="combo-confirm-icon">
                            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" width="32" height="32">
                                <path d="M10.29 3.86L1.82 18a2 2 0 001.71 3h16.94a2 2 0 001.71-3L13.71 3.86a2 2 0 00-3.42 0z" />
                                <line x1="12" y1="9" x2="12" y2="13" />
                                <line x1="12" y1="17" x2="12.01" y2="17" />
                            </svg>
                        </div>
                        <p className="combo-confirm-msg">¿Eliminar <strong>Combo {confirmarEliminar.numeroCombo}</strong>?</p>
                        <p className="combo-confirm-sub">{confirmarEliminar.descripcion}</p>
                        <div className="combo-form-actions">
                            <button className="combo-btn-secondary" onClick={() => setConfirmarEliminar(null)}>Cancelar</button>
                            <button className="combo-btn-danger" onClick={handleEliminar}>Eliminar</button>
                        </div>
                    </div>
                </Modal>
            )}

            {toast && (
                <div className={`combo-toast combo-toast--${toast.tipo}`}>
                    {toast.msg}
                </div>
            )}
        </div>
    );
};

export default Combos;