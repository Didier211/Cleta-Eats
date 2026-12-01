// Archivo: src/controllers/pedidoController.js
const { Pedido, DetallePedido, Repartidor, Combo, Cliente, Restaurante } = require('../models');
const { sequelize } = require('../config/db');
const { Op } = require('sequelize');

// ==========================================
// CREAR UN NUEVO PEDIDO
// POST /api/pedido
// ==========================================
const crearPedido = async (req, res) => {
    // Usamos una transacción para asegurar que si falla el detalle, no se guarde el pedido a medias
    const t = await sequelize.transaction();

    try {
        const {
            idCliente,
            idRestaurante,
            costoTransporte,
            subTotal,
            iva,
            montoTotal,
            detalles // Arreglo de combos { idCombo, cantidad, montoLinea }
        } = req.body;

        // 1. Validar que la información básica venga en la petición
        if (!idCliente || !idRestaurante || !detalles || detalles.length === 0) {
            await t.rollback();
            return res.status(400).json({
                error: 'Faltan datos obligatorios o el carrito está vacío'
            });
        }

        // 1.5. Validar que todos los combos pertenezcan al restaurante seleccionado
        const idCombos = detalles.map(d => d.idCombo);
        const combosValidos = await Combo.findAll({
            where: {
                id: { [Op.in]: idCombos },
                idRestaurante: idRestaurante
            },
            transaction: t
        });

        if (combosValidos.length !== detalles.length) {
            await t.rollback();
            return res.status(400).json({
                error: 'Operación denegada: Todos los combos deben pertenecer al mismo restaurante.'
            });
        }

        // 2. Buscar un repartidor disponible automáticamente (con < 4 amonestaciones)
        const repartidorDisponible = await Repartidor.findOne({
            where: {
                estado: 'disponible',
                numeroAmonestaciones: { [Op.lt]: 4 }
            },
            transaction: t
        });

        if (!repartidorDisponible) {
            await t.rollback();
            return res.status(409).json({
                error: 'Lo sentimos, no hay repartidores disponibles en este momento. Intenta de nuevo más tarde.'
            });
        }

        // 3. Crear el Pedido Principal
        const nuevoPedido = await Pedido.create({
            idCliente,
            idRestaurante,
            idRepartidor: repartidorDisponible.id, // Asignamos el repartidor encontrado
            estado: 'en preparación',
            costoTransporte: costoTransporte || 0.0,
            subTotal: subTotal || 0.0,
            iva: iva || 0.0,
            montoTotal: montoTotal || 0.0
        }, { transaction: t });

        // 4. Crear los Detalles del Pedido (Iterar sobre el carrito)
        const detallesPromises = detalles.map(detalle => {
            return DetallePedido.create({
                idPedido: nuevoPedido.id,
                idCombo: detalle.idCombo,
                cantidad: detalle.cantidad || 1,
                montoLinea: detalle.montoLinea
            }, { transaction: t });
        });

        await Promise.all(detallesPromises);

        // 5. El repartidor se mantiene como "disponible" hasta que acepte el pedido en la app móvil

        // 6. Confirmar transacción
        await t.commit();

        return res.status(201).json({
            mensaje: 'Pedido creado exitosamente',
            idPedido: nuevoPedido.id,
            repartidorAsignado: repartidorDisponible.nombre
        });

    } catch (error) {
        // Si hay cualquier error, revertimos los cambios en la base de datos
        await t.rollback();
        console.error('Error al crear el pedido:', error);
        return res.status(500).json({
            error: 'Error interno del servidor al procesar el pedido'
        });
    }
};

// ==========================================
// MARCAR PEDIDO COMO ENTREGADO
// PUT /api/pedido/:id/entregar
// ==========================================
const marcarPedidoEntregado = async (req, res) => {
    const t = await sequelize.transaction();
    try {
        const { id } = req.params;
        const pedido = await Pedido.findByPk(id, { transaction: t });

        if (!pedido) {
            await t.rollback();
            return res.status(404).json({ error: 'Pedido no encontrado' });
        }

        if (pedido.estado === 'entregado') {
            await t.rollback();
            return res.status(400).json({ error: 'El pedido ya había sido entregado.' });
        }

        // 1. Liberar al repartidor
        if (pedido.idRepartidor) {
            await Repartidor.update(
                { estado: 'disponible' },
                { where: { id: pedido.idRepartidor }, transaction: t }
            );
        }

        // 2. Actualizar el pedido
        pedido.estado = 'entregado';
        pedido.fechaHoraEntrega = new Date();
        await pedido.save({ transaction: t });

        await t.commit();
        return res.status(200).json({
            mensaje: 'Pedido entregado exitosamente. El repartidor vuelve a estar disponible.',
            fechaHoraEntrega: pedido.fechaHoraEntrega
        });

    } catch (error) {
        await t.rollback();
        console.error('Error al marcar pedido entregado:', error);
        return res.status(500).json({
            error: 'Error interno del servidor'
        });
    }
};

// ==========================================
// CONSULTAR PEDIDO ASIGNADO A UN REPARTIDOR
// GET /api/pedido/asignado/:idRepartidor
// ==========================================
const getPedidoAsignado = async (req, res) => {
    try {
        const { idRepartidor } = req.params;

        const pedido = await Pedido.findOne({
            where: {
                idRepartidor: idRepartidor,
                estado: 'en preparación'
            },
            include: [
                { model: Cliente },
                { model: Restaurante },
                {
                    model: DetallePedido,
                    include: [{ model: Combo }]
                }
            ],
            // Usamos fechaHoraRealizacion ya que el modelo Pedido no tiene createdAt
            order: [['fechaHoraRealizacion', 'ASC']]
        });

        if (!pedido) {
            return res.status(404).json({ error: 'No hay pedido asignado en preparación para este repartidor' });
        }

        return res.status(200).json(pedido);
    } catch (error) {
        console.error('Error al obtener pedido asignado:', error);
        return res.status(500).json({ error: 'Error interno del servidor al obtener pedido asignado' });
    }
};

// ==========================================
// ACEPTAR PEDIDO (REPARTIDOR)
// PUT /api/pedido/aceptar/:idPedido
// ==========================================
const aceptarPedido = async (req, res) => {
    const t = await sequelize.transaction();
    try {
        const { idPedido } = req.params;
        const pedido = await Pedido.findByPk(idPedido, { transaction: t });

        if (!pedido) {
            await t.rollback();
            return res.status(404).json({ error: 'Pedido no encontrado' });
        }

        // 1. actualizar pedido
        pedido.estado = 'en camino';
        await pedido.save({ transaction: t });

        // 2. actualizar repartidor asociado
        if (pedido.idRepartidor) {
            await Repartidor.update(
                { estado: 'ocupado' },
                { where: { id: pedido.idRepartidor }, transaction: t }
            );
        }

        await t.commit();

        // 3. retornar el pedido completo actualizado
        const pedidoActualizado = await Pedido.findByPk(idPedido, {
            include: [
                { model: Cliente },
                { model: Restaurante },
                {
                    model: DetallePedido,
                    include: [{ model: Combo }]
                }
            ]
        });

        return res.status(200).json(pedidoActualizado);
    } catch (error) {
        await t.rollback();
        console.error('Error al aceptar pedido:', error);
        return res.status(500).json({ error: 'Error interno del servidor al aceptar pedido' });
    }
};

// ==========================================
// RECHAZAR PEDIDO (REPARTIDOR)
// PUT /api/pedido/rechazar/:idPedido
// ==========================================
const rechazarPedido = async (req, res) => {
    const t = await sequelize.transaction();
    try {
        const { idPedido } = req.params;
        const pedido = await Pedido.findByPk(idPedido, { transaction: t });

        if (!pedido) {
            await t.rollback();
            return res.status(404).json({ error: 'Pedido no encontrado' });
        }

        const idRepartidorAsignado = pedido.idRepartidor;

        // 1. buscar otro repartidor disponible
        const otroRepartidor = await Repartidor.findOne({
            where: {
                estado: 'disponible',
                numeroAmonestaciones: { [Op.lt]: 4 },
                id: { [Op.ne]: idRepartidorAsignado }
            },
            transaction: t
        });

        if (otroRepartidor) {
            // 2. si encuentra: reasignar idRepartidor nuevo, mantener estado = "en preparación"
            pedido.idRepartidor = otroRepartidor.id;
            pedido.estado = 'en preparación';
            await pedido.save({ transaction: t });

            // 3. liberar repartidor que rechazó: estado = disponible
            if (idRepartidorAsignado) {
                await Repartidor.update(
                    { estado: 'disponible' },
                    { where: { id: idRepartidorAsignado }, transaction: t }
                );
            }

            await t.commit();
            return res.status(200).json({ mensaje: 'Pedido rechazado y reasignado a otro repartidor' });
        } else {
            // 4. si NO encuentra: dejar mismo repartidor asignado, retornar mensaje
            await t.rollback();
            return res.status(409).json({ error: 'No hay otro repartidor disponible para reasignar el pedido' });
        }
    } catch (error) {
        await t.rollback();
        console.error('Error al rechazar pedido:', error);
        return res.status(500).json({ error: 'Error interno del servidor al rechazar pedido' });
    }
};

// ==========================================
// OBTENER HISTORIAL DE PEDIDOS POR CLIENTE (MIS PEDIDOS)
// GET /api/pedido/cliente/:idCliente
// ==========================================
const obtenerPedidosPorCliente = async (req, res) => {
    try {
        const { idCliente } = req.params;

        const pedidos = await Pedido.findAll({
            where: { idCliente },
            order: [['fechaHoraRealizacion', 'DESC']],
            include: [
                {
                    model: Restaurante,
                    attributes: ['nombre']
                },
                {
                    model: Repartidor,
                    attributes: ['id', 'nombre']
                },
                {
                    model: DetallePedido,
                    include: [
                        {
                            model: Combo,
                            attributes: ['numeroCombo', 'descripcion']
                        }
                    ]
                }
            ]
        });

        return res.status(200).json(pedidos);
    } catch (error) {
        console.error('Error al obtener pedidos por cliente:', error);
        return res.status(500).json({ error: 'Error interno al obtener los pedidos' });
    }
};

// ==========================================
// OBTENER TODOS LOS PEDIDOS
// GET /api/pedido
// ==========================================
const obtenerPedidos = async (req, res) => {
    try {
        const pedidos = await Pedido.findAll({
            order: [['fechaHoraRealizacion', 'DESC']],
            include: [
                {
                    model: Restaurante,
                    attributes: ['nombre']
                },
                {
                    model: Repartidor,
                    attributes: ['nombre', 'numeroAmonestaciones']
                },
                {
                    model: Cliente,
                    attributes: ['nombre', 'correoElectronico']
                },
                {
                    model: DetallePedido,
                    include: [
                        {
                            model: Combo,
                            attributes: ['numeroCombo', 'descripcion']
                        }
                    ]
                }
            ]
        });

        return res.status(200).json(pedidos);
    } catch (error) {
        console.error('Error al obtener todos los pedidos:', error);
        return res.status(500).json({ error: 'Error interno al obtener los pedidos' });
    }
};

module.exports = {
    crearPedido,
    marcarPedidoEntregado,
    getPedidoAsignado,
    aceptarPedido,
    rechazarPedido,
    obtenerPedidosPorCliente,
    obtenerPedidos
};
