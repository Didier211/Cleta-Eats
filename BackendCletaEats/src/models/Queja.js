const { DataTypes } = require('sequelize');
const { sequelize } = require('../config/db');
const Repartidor = require('./Repartidor');
const Cliente = require('./Cliente');
const Pedido = require('./Pedido');

const Queja = sequelize.define('Queja', {
    id: {
        type: DataTypes.INTEGER,
        primaryKey: true,
        autoIncrement: true
    },
    idRepartidor: {
        type: DataTypes.INTEGER,
        allowNull: false,
        references: {
            model: Repartidor,
            key: 'id'
        }
    },
    idCliente: {
        type: DataTypes.INTEGER,
        allowNull: false,
        references: {
            model: Cliente,
            key: 'id'
        }
    },
    idPedido: {
        type: DataTypes.INTEGER,
        allowNull: false,
        references: {
            model: Pedido,
            key: 'id'
        }
    },
    amabilidad: {
        type: DataTypes.INTEGER,
        allowNull: false,
        validate: {
            min: 1,
            max: 5
        }
    },
    tiempoRespuesta: {
        type: DataTypes.INTEGER,
        allowNull: false,
        validate: {
            min: 1,
            max: 5
        }
    },
    presentacion: {
        type: DataTypes.INTEGER,
        allowNull: false,
        validate: {
            min: 1,
            max: 5
        }
    },
    descripcion: {
        type: DataTypes.TEXT
    },
    fecha: {
        type: DataTypes.DATE,
        defaultValue: DataTypes.NOW
    }
}, {
    tableName: 'Queja',
    timestamps: false
});

module.exports = Queja;
