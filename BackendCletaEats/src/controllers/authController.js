// Archivo: src/controllers/authController.js
// Login UNIFICADO para la app móvil (busca en Cliente Y Repartidor)
const bcrypt = require('bcryptjs');
const { Cliente, Repartidor } = require('../models');

// ==========================================
// LOGIN UNIFICADO (App Móvil)
// POST /api/auth/login
// ==========================================
const loginMovil = async (req, res) => {
    try {
        const { correoElectronico, contrasena } = req.body;

        // 1. Validar campos
        if (!correoElectronico || !contrasena) {
            return res.status(400).json({
                error: 'Todos los campos son obligatorios'
            });
        }

        // 2. Buscar primero en la tabla Cliente
        let usuario = await Cliente.findOne({ where: { correoElectronico } });
        let rol = 'cliente';

        // 3. Si no es cliente, buscar en la tabla Repartidor
        if (!usuario) {
            usuario = await Repartidor.findOne({ where: { correoElectronico } });
            rol = 'repartidor';
        }

        // 4. Si no existe en ninguna tabla
        if (!usuario) {
            return res.status(404).json({
                error: 'No existe un usuario con ese correo electrónico'
            });
        }

        // 5. Si es cliente y está suspendido → rechazar
        if (rol === 'cliente' && usuario.estado === 'suspendido') {
            return res.status(403).json({
                error: 'Tu cuenta ha sido suspendida. Contacta al administrador.'
            });
        }

        // 6. Si es repartidor, verificar si tiene 4+ amonestaciones (abandonó la empresa)
        if (rol === 'repartidor' && usuario.numeroAmonestaciones >= 4) {
            return res.status(403).json({
                error: 'Tu cuenta ha sido desactivada por acumulación de amonestaciones.'
            });
        }

        // 7. Comparar contraseña
        const contrasenaValida = await bcrypt.compare(contrasena, usuario.contrasena);

        if (!contrasenaValida) {
            return res.status(401).json({
                error: 'Contraseña incorrecta'
            });
        }

        // 8. Respuesta exitosa con datos del usuario y su rol
        const datosUsuario = {
            id: usuario.id,
            nombre: usuario.nombre,
            correoElectronico: usuario.correoElectronico,
            cedula: usuario.cedula,
            numeroCelular: usuario.numeroCelular,
            rol: rol
        };

        // Agregar campos extras según el rol
        if (rol === 'cliente') {
            datosUsuario.estado = usuario.estado;
            datosUsuario.direccionExacta = usuario.direccionExacta;
            datosUsuario.latitud = usuario.latitud;
            datosUsuario.longitud = usuario.longitud;
            datosUsuario.numeroTarjeta = usuario.numeroTarjeta;
        } else if (rol === 'repartidor') {
            datosUsuario.estado = usuario.estado;
            datosUsuario.numeroAmonestaciones = usuario.numeroAmonestaciones;
            datosUsuario.kmRecorridosDiarios = usuario.kmRecorridosDiarios;
        }

        return res.status(200).json({
            mensaje: 'Inicio de sesión exitoso',
            usuario: datosUsuario
        });

    } catch (error) {
        console.error('Error en login móvil:', error.message);
        return res.status(500).json({
            error: 'Error interno del servidor'
        });
    }
};

module.exports = {
    loginMovil
};
