// Archivo: src/routes/authRoutes.js
// Login unificado para la app móvil
const express = require('express');
const router = express.Router();
const { loginMovil } = require('../controllers/authController');

// POST /api/auth/login - Login unificado (busca en Cliente y Repartidor)
router.post('/login', loginMovil);

module.exports = router;
