// Archivo: src/controllers/repartidorController.js
const bcrypt = require('bcryptjs');
const { Repartidor } = require('../models');

// ==========================================
// REGISTRAR UN NUEVO REPARTIDOR
// POST /api/repartidor/register
// ==========================================
const registrarRepartidor = async (req, res) => {
    try {
        const { cedula, nombre, correoElectronico, contrasena, numeroCelular, direccionExacta } = req.body;

        // 1. Validar campos obligatorios
        if (!cedula || !nombre || !correoElectronico || !contrasena || !numeroCelular) {
            return res.status(400).json({
                error: 'Todos los campos obligatorios deben estar completos'
            });
        }

        // 2. Validar formato de correo electrónico
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        if (!emailRegex.test(correoElectronico)) {
            return res.status(400).json({
                error: 'El formato del correo electrónico no es válido'
            });
        }

        // 3. Verificar que la cédula no esté registrada
        const cedulaExistente = await Repartidor.findOne({ where: { cedula } });
        if (cedulaExistente) {
            return res.status(409).json({
                error: 'Ya existe un repartidor con esa cédula'
            });
        }

        // 4. Verificar que el correo no esté registrado
        const correoExistente = await Repartidor.findOne({ where: { correoElectronico } });
        if (correoExistente) {
            return res.status(409).json({
                error: 'Este correo electrónico ya está registrado'
            });
        }

        // 5. Verificar que el celular no esté registrado
        const celularExistente = await Repartidor.findOne({ where: { numeroCelular } });
        if (celularExistente) {
            return res.status(409).json({
                error: 'Este número de celular ya está registrado'
            });
        }

        // 6. Hashear la contraseña
        const salt = await bcrypt.genSalt(10);
        const contrasenaHasheada = await bcrypt.hash(contrasena, salt);

        // 7. Crear el repartidor
        const nuevoRepartidor = await Repartidor.create({
            cedula,
            nombre,
            correoElectronico,
            contrasena: contrasenaHasheada,
            numeroCelular,
            direccionExacta: direccionExacta || null,
            rol: 'repartidor',
            estado: 'disponible'
        });

        // 8. Responder con éxito
        return res.status(201).json({
            mensaje: 'Repartidor registrado exitosamente',
            repartidor: {
                id: nuevoRepartidor.id,
                cedula: nuevoRepartidor.cedula,
                nombre: nuevoRepartidor.nombre,
                correoElectronico: nuevoRepartidor.correoElectronico,
                numeroCelular: nuevoRepartidor.numeroCelular,
                rol: nuevoRepartidor.rol,
                estado: nuevoRepartidor.estado
            }
        });

    } catch (error) {
        console.error('Error al registrar repartidor:', error.message);
        return res.status(500).json({
            error: 'Error interno del servidor'
        });
    }
};

// ==========================================
// OBTENER TODOS LOS REPARTIDORES
// GET /api/repartidor
// ==========================================
const obtenerRepartidores = async (req, res) => {
    try {
        const repartidores = await Repartidor.findAll({
            attributes: { exclude: ['contrasena'] }
        });
        return res.status(200).json(repartidores);
    } catch (error) {
        console.error('Error al obtener repartidores:', error.message);
        return res.status(500).json({
            error: 'Error interno del servidor'
        });
    }
};

// ==========================================
// OBTENER REPARTIDOR POR ID
// GET /api/repartidor/:id
// ==========================================
const obtenerRepartidorPorId = async (req, res) => {
    try {
        const { id } = req.params;
        const repartidor = await Repartidor.findByPk(id, {
            attributes: { exclude: ['contrasena'] }
        });

        if (!repartidor) {
            return res.status(404).json({
                error: 'Repartidor no encontrado'
            });
        }

        return res.status(200).json(repartidor);
    } catch (error) {
        console.error('Error al obtener repartidor:', error.message);
        return res.status(500).json({
            error: 'Error interno del servidor'
        });
    }
};

// ==========================================
// ACTUALIZAR DATOS GENERALES DEL REPARTIDOR
// PUT /api/repartidor/:id
// ==========================================
const actualizarRepartidor = async (req, res) => {
    try {
        const { id } = req.params;
        const { nombre, direccionExacta, numeroCelular, correoElectronico, numeroTarjeta, estado } = req.body;

        const repartidor = await Repartidor.findByPk(id);

        if (!repartidor) {
            return res.status(404).json({
                error: 'Repartidor no encontrado'
            });
        }

        // Validaciones de unicidad si cambia correo o celular
        if (correoElectronico && correoElectronico !== repartidor.correoElectronico) {
            const correoExistente = await Repartidor.findOne({ where: { correoElectronico } });
            if (correoExistente) {
                return res.status(409).json({
                    error: 'Este correo electrónico ya está en uso'
                });
            }
        }

        if (numeroCelular && numeroCelular !== repartidor.numeroCelular) {
            const celularExistente = await Repartidor.findOne({ where: { numeroCelular } });
            if (celularExistente) {
                return res.status(409).json({
                    error: 'Este número de celular ya está en uso'
                });
            }
        }

        // Actualizar datos
        await repartidor.update({
            nombre: nombre !== undefined ? nombre : repartidor.nombre,
            direccionExacta: direccionExacta !== undefined ? direccionExacta : repartidor.direccionExacta,
            numeroCelular: numeroCelular !== undefined ? numeroCelular : repartidor.numeroCelular,
            correoElectronico: correoElectronico !== undefined ? correoElectronico : repartidor.correoElectronico,
            numeroTarjeta: numeroTarjeta !== undefined ? numeroTarjeta : repartidor.numeroTarjeta,
            estado: estado !== undefined ? estado : repartidor.estado
        });

        const repartidorActualizado = await Repartidor.findByPk(id, {
            attributes: { exclude: ['contrasena'] }
        });

        return res.status(200).json({
            mensaje: 'Repartidor actualizado exitosamente',
            repartidor: repartidorActualizado
        });

    } catch (error) {
        console.error('Error al actualizar repartidor:', error.message);
        return res.status(500).json({
            error: 'Error interno del servidor'
        });
    }
};

// ==========================================
// ACTUALIZAR CONTRASEÑA DEL REPARTIDOR
// PUT /api/repartidor/:id/password
// ==========================================
const actualizarContrasenaRepartidor = async (req, res) => {
    try {
        const { id } = req.params;
        const { contrasena } = req.body;

        if (!contrasena) {
            return res.status(400).json({
                error: 'La nueva contraseña es obligatoria'
            });
        }

        const repartidor = await Repartidor.findByPk(id);

        if (!repartidor) {
            return res.status(404).json({
                error: 'Repartidor no encontrado'
            });
        }

        const salt = await bcrypt.genSalt(10);
        const contrasenaHasheada = await bcrypt.hash(contrasena, salt);

        await repartidor.update({ contrasena: contrasenaHasheada });

        return res.status(200).json({
            mensaje: 'Contraseña actualizada exitosamente'
        });

    } catch (error) {
        console.error('Error al actualizar contraseña:', error.message);
        return res.status(500).json({
            error: 'Error interno del servidor'
        });
    }
};

// ==========================================
// ELIMINAR REPARTIDOR
// DELETE /api/repartidor/:id
// ==========================================
const eliminarRepartidor = async (req, res) => {
    try {
        const { id } = req.params;
        
        const repartidor = await Repartidor.findByPk(id);

        if (!repartidor) {
            return res.status(404).json({
                error: 'Repartidor no encontrado'
            });
        }

        await repartidor.destroy();

        return res.status(200).json({
            mensaje: 'Repartidor eliminado exitosamente'
        });

    } catch (error) {
        console.error('Error al eliminar repartidor:', error.message);
        return res.status(500).json({
            error: 'Error interno del servidor'
        });
    }
};

module.exports = {
    registrarRepartidor,
    obtenerRepartidores,
    obtenerRepartidorPorId,
    actualizarRepartidor,
    actualizarContrasenaRepartidor,
    eliminarRepartidor
};
