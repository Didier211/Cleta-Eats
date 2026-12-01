// Archivo: src/routes/pedidoRoutes.js
const express = require('express');
const router = express.Router();
const { crearPedido, marcarPedidoEntregado, getPedidoAsignado, aceptarPedido, rechazarPedido, obtenerPedidosPorCliente, obtenerPedidos } = require('../controllers/pedidoController');

// GET /api/pedido - Obtener todos los pedidos
router.get('/', obtenerPedidos);

// POST /api/pedido - Crear un nuevo pedido con sus detalles
router.post('/', crearPedido);

// GET /api/pedido/cliente/:idCliente - Obtener historial de pedidos de un cliente
router.get('/cliente/:idCliente', obtenerPedidosPorCliente);

// PUT /api/pedido/:id/entregar - Marcar pedido como entregado (libera al repartidor)
router.put('/:id/entregar', marcarPedidoEntregado);

// GET /api/pedido/asignado/:idRepartidor - Consultar pedido asignado a un repartidor
router.get('/asignado/:idRepartidor', getPedidoAsignado);

// PUT /api/pedido/aceptar/:idPedido - Aceptar un pedido
router.put('/aceptar/:idPedido', aceptarPedido);

// PUT /api/pedido/rechazar/:idPedido - Rechazar un pedido
router.put('/rechazar/:idPedido', rechazarPedido);

module.exports = router;
