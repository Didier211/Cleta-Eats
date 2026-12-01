const { DataTypes } = require('sequelize');
const { sequelize } = require('../config/db');

const Repartidor = sequelize.define('Repartidor', {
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
        type: DataTypes.ENUM('repartidor'),
        defaultValue: 'repartidor'
    },
    direccionExacta: {
        type: DataTypes.TEXT
    },
    numeroCelular: {
        type: DataTypes.STRING(15),
        allowNull: false,
        unique: true
    },
    numeroTarjeta: {
        type: DataTypes.STRING(20)
    },
    estado: {
        type: DataTypes.ENUM('disponible', 'ocupado'),
        defaultValue: 'disponible'
    },
    distanciaPedido: {
        type: DataTypes.DECIMAL(10, 2),
        defaultValue: 0.0
    },
    kmRecorridosDiarios: {
        type: DataTypes.DECIMAL(10, 2),
        defaultValue: 0.0
    },
    costoKmHabil: {
        type: DataTypes.INTEGER,
        defaultValue: 1000
    },
    costoKmFeriado: {
        type: DataTypes.INTEGER,
        defaultValue: 1500
    },
    numeroAmonestaciones: {
        type: DataTypes.INTEGER,
        defaultValue: 0
    }
}, {
    tableName: 'Repartidor',
    timestamps: false
});

module.exports = Repartidor;
