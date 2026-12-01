const express = require('express');
const router = express.Router();
const comboController = require('../controllers/comboController');

// Rutas para Combo
// POST /api/combo
router.post('/', comboController.createCombo);

// GET /api/combo/restaurante/:idRestaurante (Obtener todos los combos de un restaurante)
router.get('/restaurante/:idRestaurante', comboController.getCombosByRestaurante);

// GET /api/combo/:id
router.get('/:id', comboController.getComboById);

// PUT /api/combo/:id
router.put('/:id', comboController.updateCombo);

// DELETE /api/combo/:id
router.delete('/:id', comboController.deleteCombo);

module.exports = router;
