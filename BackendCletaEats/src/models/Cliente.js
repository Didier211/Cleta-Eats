const { DataTypes } = require('sequelize');
const { sequelize } = require('../config/db');

const Cliente = sequelize.define('Cliente', {
    id: {
        type: DataTypes.INTEGER,
        primaryKey: true,
        autoIncrement: true
    },
    cedula: {
        type: DataTypes.STRING(20),
        allowNull: false,
        unique: true
    },
    nombre: {
        type: DataTypes.STRING(100),
        allowNull: false
    },
    direccionExacta: {
        type: DataTypes.TEXT
    },
    numeroTarjeta: {
        type: DataTypes.STRING(20)
    },
    numeroCelular: {
        type: DataTypes.STRING(15),
        allowNull: false,
        unique: true
    },
    correoElectronico: {
        type: DataTypes.STRING(100),
        allowNull: false,
        unique: true
    },
    contrasena: {
        type: DataTypes.STRING(255),
        allowNull: false
    },
    rol: {
        type: DataTypes.ENUM('cliente'),
        defaultValue: 'cliente'
    },
    latitud: {
        type: DataTypes.DOUBLE,
        allowNull: true
    },
    longitud: {
        type: DataTypes.DOUBLE,
        allowNull: true
    },
    estado: {
        type: DataTypes.ENUM('activo', 'suspendido'),
        defaultValue: 'activo'
    }
}, {
    tableName: 'Cliente',
    timestamps: false
});

module.exports = Cliente;
