const { DataTypes } = require('sequelize');
const { sequelize } = require('../config/db');
const Cliente = require('./Cliente');
const Restaurante = require('./Restaurante');
const Repartidor = require('./Repartidor');

const Pedido = sequelize.define('Pedido', {
    id: {
        type: DataTypes.INTEGER,
        primaryKey: true,
        autoIncrement: true
    },
    idCliente: {
        type: DataTypes.INTEGER,
        allowNull: false,
        references: {
            model: Cliente,
            key: 'id'
        }
    },
    idRestaurante: {
        type: DataTypes.INTEGER,
        allowNull: false,
        references: {
            model: Restaurante,
            key: 'id'
        }
    },
    idRepartidor: {
        type: DataTypes.INTEGER,
        allowNull: false,
        references: {
            model: Repartidor,
            key: 'id'
        }
    },
    estado: {
        type: DataTypes.ENUM('en preparación', 'en camino', 'suspendido', 'entregado'),
        defaultValue: 'en preparación'
    },
    fechaHoraRealizacion: {
        type: DataTypes.DATE,
        defaultValue: DataTypes.NOW
    },
    fechaHoraEntrega: {
        type: DataTypes.DATE
    },
    costoTransporte: {
        type: DataTypes.DECIMAL(10, 2),
        defaultValue: 0.0
    },
    subTotal: {
        type: DataTypes.DECIMAL(10, 2),
        defaultValue: 0.0
    },
    iva: {
        type: DataTypes.DECIMAL(10, 2),
        defaultValue: 0.0
    },
    montoTotal: {
        type: DataTypes.DECIMAL(10, 2),
        defaultValue: 0.0
    }
}, {
    tableName: 'Pedido',
    timestamps: false
});

module.exports = Pedido;
