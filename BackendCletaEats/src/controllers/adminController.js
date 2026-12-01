// Archivo: src/controllers/adminController.js
const bcrypt = require('bcryptjs');
const { Admin } = require('../models');

// ==========================================
// REGISTRAR UN NUEVO ADMIN
// POST /api/admin/register
// ==========================================
const registrarAdmin = async (req, res) => {
    try {
        const { correoElectronico, contrasena } = req.body;

        // 1. Validar que ambos campos estén presentes
        if (!correoElectronico || !contrasena) {
            return res.status(400).json({
                error: 'Todos los campos son obligatorios'
            });
        }

        // 2. Validar formato de correo electrónico
        const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        if (!emailRegex.test(correoElectronico)) {
            return res.status(400).json({
                error: 'El formato del correo electrónico no es válido'
            });
        }

        // 3. Verificar que el correo no esté ya registrado
        const adminExistente = await Admin.findOne({
            where: { correoElectronico }
        });

        if (adminExistente) {
            return res.status(409).json({
                error: 'Este correo electrónico ya está registrado'
            });
        }

        // 4. Hashear la contraseña (10 salt rounds)
        const salt = await bcrypt.genSalt(10);
        const contrasenaHasheada = await bcrypt.hash(contrasena, salt);

        // 5. Crear el admin en la base de datos
        const nuevoAdmin = await Admin.create({
            correoElectronico,
            contrasena: contrasenaHasheada
        });

        // 6. Responder con éxito (sin devolver la contraseña)
        return res.status(201).json({
            mensaje: 'Admin registrado exitosamente',
            admin: {
                id: nuevoAdmin.id,
                correoElectronico: nuevoAdmin.correoElectronico
            }
        });

    } catch (error) {
        console.error('Error al registrar admin:', error.message);
        return res.status(500).json({
            error: 'Error interno del servidor'
        });
    }
};

// ==========================================
// LOGIN DE ADMIN
// POST /api/admin/login
// ==========================================
const loginAdmin = async (req, res) => {
    try {
        const { correoElectronico, contrasena } = req.body;

        // 1. Validar que ambos campos estén presentes
        if (!correoElectronico || !contrasena) {
            return res.status(400).json({
                error: 'Todos los campos son obligatorios'
            });
        }

        // 2. Buscar el admin por correo electrónico
        const admin = await Admin.findOne({
            where: { correoElectronico }
        });

        if (!admin) {
            return res.status(404).json({
                error: 'No existe un administrador con ese correo'
            });
        }

        // 3. Comparar la contraseña ingresada con la hasheada en la DB
        const contrasenaValida = await bcrypt.compare(contrasena, admin.contrasena);

        if (!contrasenaValida) {
            return res.status(401).json({
                error: 'Contraseña incorrecta'
            });
        }

        // 4. Responder con éxito (sin devolver la contraseña)
        return res.status(200).json({
            mensaje: 'Inicio de sesión exitoso',
            admin: {
                id: admin.id,
                correoElectronico: admin.correoElectronico
            }
        });

    } catch (error) {
        console.error('Error al iniciar sesión:', error.message);
        return res.status(500).json({
            error: 'Error interno del servidor'
        });
    }
};

module.exports = {
    registrarAdmin,
    loginAdmin
};
