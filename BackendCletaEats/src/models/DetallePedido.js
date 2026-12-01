const { DataTypes } = require('sequelize');
const { sequelize } = require('../config/db');
const Pedido = require('./Pedido');
const Combo = require('./Combo');

const DetallePedido = sequelize.define('DetallePedido', {
    id: {
        type: DataTypes.INTEGER,
        primaryKey: true,
        autoIncrement: true
    },
    idPedido: {
        type: DataTypes.INTEGER,
        allowNull: false,
        references: {
            model: Pedido,
            key: 'id'
        },
        onDelete: 'CASCADE'
    },
    idCombo: {
        type: DataTypes.INTEGER,
        allowNull: false,
        references: {
            model: Combo,
            key: 'id'
        }
    },
    cantidad: {
        type: DataTypes.INTEGER,
        allowNull: false,
        defaultValue: 1
    },
    montoLinea: {
        type: DataTypes.DECIMAL(10, 2),
        allowNull: false
    }
}, {
    tableName: 'DetallePedido',
    timestamps: false
});

module.exports = DetallePedido;
