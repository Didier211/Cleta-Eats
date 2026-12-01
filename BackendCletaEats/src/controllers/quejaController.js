const { Queja, Pedido, Repartidor, Cliente } = require('../models');

// Crear una queja
const crearQueja = async (req, res) => {
    try {
        const { idRepartidor, idCliente, idPedido, amabilidad, tiempoRespuesta, presentacion, descripcion } = req.body;

        // Validar que el pedido exista y coincida con el cliente y repartidor
        const pedido = await Pedido.findByPk(idPedido);
        if (!pedido) {
            return res.status(404).json({ mensaje: 'Pedido no encontrado.' });
        }

        if (pedido.idCliente !== idCliente || pedido.idRepartidor !== idRepartidor) {
            return res.status(400).json({ mensaje: 'El pedido no corresponde a este cliente o repartidor.' });
        }

        // Verificar si ya existe una queja para este pedido
        const quejaExistente = await Queja.findOne({ where: { idPedido } });
        if (quejaExistente) {
            return res.status(400).json({ mensaje: 'Ya existe una queja registrada para este pedido.' });
        }

        // Validar que los valores de calificación estén entre 1 y 5
        const calificaciones = [amabilidad, tiempoRespuesta, presentacion];
        if (calificaciones.some(c => c < 1 || c > 5)) {
            return res.status(400).json({ mensaje: 'Las calificaciones deben estar entre 1 y 5.' });
        }

        // Crear la queja
        const nuevaQueja = await Queja.create({
            idRepartidor,
            idCliente,
            idPedido,
            amabilidad,
            tiempoRespuesta,
            presentacion,
            descripcion
        });

        // Lógica de negocio: Toda queja suma una amonestación
        const repartidor = await Repartidor.findByPk(idRepartidor);
        if (repartidor) {
            repartidor.numeroAmonestaciones += 1;

            // Con 4 amonestaciones cambia estado a suspendido
            if (repartidor.numeroAmonestaciones >= 4) {
                repartidor.estado = "suspendido";
            }

            await repartidor.save();
        }

        return res.status(201).json({
            mensaje: 'Queja registrada exitosamente.',
            queja: nuevaQueja
        });

    } catch (error) {
        console.error('Error al crear queja:', error);
        return res.status(500).json({ mensaje: 'Error interno del servidor.' });
    }
};

// Obtener todas las quejas
const obtenerQuejas = async (req, res) => {
    try {
        const quejas = await Queja.findAll({
            include: [
                { model: Repartidor, attributes: ['id', 'nombre', 'numeroAmonestaciones'] },
                { model: Cliente, attributes: ['id', 'nombre'] },
                { model: Pedido, attributes: ['id', 'estado'] }
            ]
        });
        return res.status(200).json(quejas);
    } catch (error) {
        console.error('Error al obtener quejas:', error);
        return res.status(500).json({ mensaje: 'Error interno del servidor.' });
    }
};

// Obtener quejas filtradas por repartidor
const obtenerQuejasPorRepartidor = async (req, res) => {
    try {
        const { idRepartidor } = req.params;

        const quejas = await Queja.findAll({
            where: { idRepartidor },
            include: [
                { model: Cliente, attributes: ['id', 'nombre'] },
                { model: Pedido, attributes: ['id', 'estado'] }
            ]
        });

        return res.status(200).json(quejas);
    } catch (error) {
        console.error('Error al obtener quejas por repartidor:', error);
        return res.status(500).json({ mensaje: 'Error interno del servidor.' });
    }
};

module.exports = {
    crearQueja,
    obtenerQuejas,
    obtenerQuejasPorRepartidor
};