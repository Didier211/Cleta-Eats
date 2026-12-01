// Archivo: src/routes/adminRoutes.js
const express = require('express');
const router = express.Router();
const { registrarAdmin, loginAdmin } = require('../controllers/adminController');

// POST /api/admin/register - Registrar un nuevo admin
router.post('/register', registrarAdmin);

// POST /api/admin/login - Iniciar sesión como admin
router.post('/login', loginAdmin);

module.exports = router;
