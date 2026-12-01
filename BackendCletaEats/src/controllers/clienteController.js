// Archivo: src/controllers/clienteController.js
const bcrypt = require('bcryptjs');
const { Cliente } = require('../models');

// ==========================================
// REGISTRAR UN NUEVO CLIENTE
// POST /api/cliente/register
// ==========================================
const registrarCliente = async (req, res) => {
    try {
        const { cedula, nombre, correoElectronico, contrasena, numeroCelular, direccionExacta, latitud, longitud } = req.body;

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
        const cedulaExistente = await Cliente.findOne({ where: { cedula } });
        if (cedulaExistente) {
            return res.status(409).json({
                error: 'Ya existe un cliente con esa cédula'
            });
        }

        // 4. Verificar que el correo no esté registrado
        const correoExistente = await Cliente.findOne({ where: { correoElectronico } });
        if (correoExistente) {
            return res.status(409).json({
                error: 'Este correo electrónico ya está registrado'
            });
        }

        // 5. Verificar que el celular no esté registrado
        const celularExistente = await Cliente.findOne({ where: { numeroCelular } });
        if (celularExistente) {
            return res.status(409).json({
                error: 'Este número de celular ya está registrado'
            });
        }

        // 6. Hashear la contraseña
        const salt = await bcrypt.genSalt(10);
        const contrasenaHasheada = await bcrypt.hash(contrasena, salt);

        // 7. Crear el cliente
        const nuevoCliente = await Cliente.create({
            cedula,
            nombre,
            correoElectronico,
            contrasena: contrasenaHasheada,
            numeroCelular,
            direccionExacta: direccionExacta || null,
            latitud: latitud || null,
            longitud: longitud || null,
            rol: 'cliente',
            estado: 'activo'
        });

        // 8. Responder con éxito
        return res.status(201).json({
            mensaje: 'Cliente registrado exitosamente',
            cliente: {
                id: nuevoCliente.id,
                cedula: nuevoCliente.cedula,
                nombre: nuevoCliente.nombre,
                correoElectronico: nuevoCliente.correoElectronico,
                numeroCelular: nuevoCliente.numeroCelular,
                rol: nuevoCliente.rol,
                estado: nuevoCliente.estado
            }
        });

    } catch (error) {
        console.error('Error al registrar cliente:', error.message);
        return res.status(500).json({
            error: 'Error interno del servidor'
        });
    }
};

// ==========================================
// OBTENER TODOS LOS CLIENTES
// GET /api/cliente
// ==========================================
const obtenerClientes = async (req, res) => {
    try {
        const clientes = await Cliente.findAll({
            attributes: { exclude: ['contrasena'] }
        });
        return res.status(200).json(clientes);
    } catch (error) {
        console.error('Error al obtener clientes:', error.message);
        return res.status(500).json({
            error: 'Error interno del servidor'
        });
    }
};

// ==========================================
// OBTENER CLIENTE POR ID
// GET /api/cliente/:id
// ==========================================
const obtenerClientePorId = async (req, res) => {
    try {
        const { id } = req.params;
        const cliente = await Cliente.findByPk(id, {
            attributes: { exclude: ['contrasena'] }
        });

        if (!cliente) {
            return res.status(404).json({
                error: 'Cliente no encontrado'
            });
        }

        return res.status(200).json(cliente);
    } catch (error) {
        console.error('Error al obtener cliente:', error.message);
        return res.status(500).json({
            error: 'Error interno del servidor'
        });
    }
};

// ==========================================
// ACTUALIZAR DATOS GENERALES DEL CLIENTE
// PUT /api/cliente/:id
// ==========================================
const actualizarCliente = async (req, res) => {
    try {
        const { id } = req.params;
        const { nombre, cedula, direccionExacta, numeroTarjeta, numeroCelular, correoElectronico, estado, latitud, longitud } = req.body;

        const cliente = await Cliente.findByPk(id);

        if (!cliente) {
            return res.status(404).json({
                error: 'Cliente no encontrado'
            });
        }

        // Validaciones de unicidad si cambian campos únicos
        if (cedula && cedula !== cliente.cedula) {
            const cedulaExistente = await Cliente.findOne({ where: { cedula } });
            if (cedulaExistente) {
                return res.status(409).json({
                    error: 'Esta cédula ya está en uso por otro cliente'
                });
            }
        }

        // Validaciones de unicidad si cambia correo o celular
        if (correoElectronico && correoElectronico !== cliente.correoElectronico) {
            const correoExistente = await Cliente.findOne({ where: { correoElectronico } });
            if (correoExistente) {
                return res.status(409).json({
                    error: 'Este correo electrónico ya está en uso'
                });
            }
        }

        if (numeroCelular && numeroCelular !== cliente.numeroCelular) {
            const celularExistente = await Cliente.findOne({ where: { numeroCelular } });
            if (celularExistente) {
                return res.status(409).json({
                    error: 'Este número de celular ya está en uso'
                });
            }
        }

        // Actualizar datos
        await cliente.update({
            nombre: nombre !== undefined ? nombre : cliente.nombre,
            cedula: cedula !== undefined ? cedula : cliente.cedula,
            direccionExacta: direccionExacta !== undefined ? direccionExacta : cliente.direccionExacta,
            numeroTarjeta: numeroTarjeta !== undefined ? numeroTarjeta : cliente.numeroTarjeta,
            numeroCelular: numeroCelular !== undefined ? numeroCelular : cliente.numeroCelular,
            correoElectronico: correoElectronico !== undefined ? correoElectronico : cliente.correoElectronico,
            estado: estado !== undefined ? estado : cliente.estado,
            latitud: latitud !== undefined ? latitud : cliente.latitud,
            longitud: longitud !== undefined ? longitud : cliente.longitud
        });

        const clienteActualizado = await Cliente.findByPk(id, {
            attributes: { exclude: ['contrasena'] }
        });

        return res.status(200).json({
            mensaje: 'Cliente actualizado exitosamente',
            cliente: clienteActualizado
        });

    } catch (error) {
        console.error('Error al actualizar cliente:', error.message);
        return res.status(500).json({
            error: 'Error interno del servidor'
        });
    }
};

// ==========================================
// ACTUALIZAR CONTRASEÑA DEL CLIENTE
// PUT /api/cliente/:id/password
// ==========================================
const actualizarContrasenaCliente = async (req, res) => {
    try {
        const { id } = req.params;
        const { contrasena } = req.body;

        if (!contrasena) {
            return res.status(400).json({
                error: 'La nueva contraseña es obligatoria'
            });
        }

        const cliente = await Cliente.findByPk(id);

        if (!cliente) {
            return res.status(404).json({
                error: 'Cliente no encontrado'
            });
        }

        const salt = await bcrypt.genSalt(10);
        const contrasenaHasheada = await bcrypt.hash(contrasena, salt);

        await cliente.update({ contrasena: contrasenaHasheada });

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
// ELIMINAR CLIENTE
// DELETE /api/cliente/:id
// ==========================================
const eliminarCliente = async (req, res) => {
    try {
        const { id } = req.params;
        
        const cliente = await Cliente.findByPk(id);

        if (!cliente) {
            return res.status(404).json({
                error: 'Cliente no encontrado'
            });
        }

        await cliente.destroy();

        return res.status(200).json({
            mensaje: 'Cliente eliminado exitosamente'
        });

    } catch (error) {
        console.error('Error al eliminar cliente:', error.message);
        return res.status(500).json({
            error: 'Error interno del servidor'
        });
    }
};

module.exports = {
    registrarCliente,
    obtenerClientes,
    obtenerClientePorId,
    actualizarCliente,
    actualizarContrasenaCliente,
    eliminarCliente
};
