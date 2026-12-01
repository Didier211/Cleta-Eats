import { Navigate } from 'react-router-dom';

/**
 * ProtectedRoute - Componente que protege rutas privadas.
 * Si no hay un admin en localStorage, redirige al login.
 * Esto evita que alguien acceda al dashboard sin estar logueado
 * o que vuelva atrás con el navegador después de hacer logout.
 */
const ProtectedRoute = ({ children }) => {
  const admin = localStorage.getItem('admin');

  if (!admin) {
    return <Navigate to="/login" replace />;
  }

  return children;
};

export default ProtectedRoute;
