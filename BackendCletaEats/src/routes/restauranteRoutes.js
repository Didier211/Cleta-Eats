const express = require('express');
const router = express.Router();
const restauranteController = require('../controllers/restauranteController');

// Rutas para Restaurante
// POST /api/restaurante
router.post('/', restauranteController.createRestaurante);

// GET /api/restaurante
router.get('/', restauranteController.getAllRestaurantes);

// GET /api/restaurante/:id
router.get('/:id', restauranteController.getRestauranteById);

// PUT /api/restaurante/:id
router.put('/:id', restauranteController.updateRestaurante);

// DELETE /api/restaurante/:id
router.delete('/:id', restauranteController.deleteRestaurante);

module.exports = router;
