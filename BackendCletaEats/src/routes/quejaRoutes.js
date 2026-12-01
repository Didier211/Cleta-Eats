const express = require('express');
const router = express.Router();
const quejaController = require('../controllers/quejaController');

// Rutas para Quejas
router.post('/', quejaController.crearQueja);
router.get('/', quejaController.obtenerQuejas);
router.get('/repartidor/:idRepartidor', quejaController.obtenerQuejasPorRepartidor);

module.exports = router;
