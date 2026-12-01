import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import LandingPage from './components/LandingPage';
import LoginPage from './components/LoginPage';
import RegisterPage from './components/RegisterPage';
import Dashboard from './components/Dashboard';
import ProtectedRoute from './components/ProtectedRoute';
import ClienteList from './components/ClienteList';
import RepartidorList from './components/RepartidorList';
import Restaurantes from './components/Restaurantes';
import Combos from './components/Combos';
import PedidosList from './components/PedidosList';
import QuejasList from './components/QuejasList';
import Reportes from './components/Reportes';
import './App.css';

function App() {
  return (
    <Router>
      <Routes>
        <Route path="/" element={<LandingPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route path="/dashboard" element={

          <ProtectedRoute>
            <Dashboard />
          </ProtectedRoute>
        } />
        <Route path="/clientes" element={
          <ProtectedRoute>
            <ClienteList />
          </ProtectedRoute>
        } />
        <Route path="/repartidores" element={
          <ProtectedRoute>
            <RepartidorList />
          </ProtectedRoute>
        } />
        <Route path="/restaurantes" element={
          <ProtectedRoute>
            <Restaurantes />
          </ProtectedRoute>
        } />
        <Route path="/restaurantes/:idRestaurante/combos" element={
          <ProtectedRoute>
            <Combos />
          </ProtectedRoute>
        } />
        <Route path="/pedidos" element={
          <ProtectedRoute>
            <PedidosList />
          </ProtectedRoute>
        } />
        <Route path="/pedidos/:idRepartidor" element={
          <ProtectedRoute>
            <PedidosList />
          </ProtectedRoute>
        } />

        <Route path="/quejas" element={
          <ProtectedRoute>
            <QuejasList />
          </ProtectedRoute>
        } />
        <Route path="/quejas/:idRepartidor" element={
          <ProtectedRoute>
            <QuejasList />
          </ProtectedRoute>
        } />
        <Route path="/reportes" element={
          <ProtectedRoute>
            <Reportes />
          </ProtectedRoute>
        } />
      </Routes>
    </Router>
  );
}

export default App;
