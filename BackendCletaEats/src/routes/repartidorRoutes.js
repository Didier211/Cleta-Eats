// Archivo: src/routes/repartidorRoutes.js
const express = require('express');
const router = express.Router();
const { 
    registrarRepartidor, 
    obtenerRepartidores, 
    obtenerRepartidorPorId, 
    actualizarRepartidor, 
    actualizarContrasenaRepartidor, 
    eliminarRepartidor 
} = require('../controllers/repartidorController');

// POST /api/repartidor/register - Registrar un nuevo repartidor
router.post('/register', registrarRepartidor);

// GET /api/repartidor - Obtener todos los repartidores
router.get('/', (req, res) => {
    console.log('--- Ruta GET /api/repartidor alcanzada ---');
    obtenerRepartidores(req, res);
});

// GET /api/repartidor/:id - Obtener un repartidor por su ID
router.get('/:id', obtenerRepartidorPorId);

// PUT /api/repartidor/:id - Actualizar datos generales de un repartidor
router.put('/:id', actualizarRepartidor);

// PUT /api/repartidor/:id/password - Actualizar contraseña de un repartidor
router.put('/:id/password', actualizarContrasenaRepartidor);

// DELETE /api/repartidor/:id - Eliminar un repartidor
router.delete('/:id', eliminarRepartidor);

module.exports = router;
