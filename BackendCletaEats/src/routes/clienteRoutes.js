// Archivo: src/routes/clienteRoutes.js
const express = require('express');
const router = express.Router();
const {
    registrarCliente,
    obtenerClientes,
    obtenerClientePorId,
    actualizarCliente,
    actualizarContrasenaCliente,
    eliminarCliente
} = require('../controllers/clienteController');

// POST /api/cliente/register - Registrar un nuevo cliente
router.post('/register', registrarCliente);

// GET /api/cliente - Obtener todos los clientes
router.get('/', (req, res) => {
    console.log('--- Ruta GET /api/cliente alcanzada ---');
    obtenerClientes(req, res);
});

// GET /api/cliente/:id - Obtener un cliente por su ID
router.get('/:id', obtenerClientePorId);

// PUT /api/cliente/:id - Actualizar datos generales de un cliente
router.put('/:id', actualizarCliente);

// PUT /api/cliente/:id/password - Actualizar contraseña de un cliente
router.put('/:id/password', actualizarContrasenaCliente);

// DELETE /api/cliente/:id - Eliminar un cliente
router.delete('/:id', eliminarCliente);

module.exports = router;
