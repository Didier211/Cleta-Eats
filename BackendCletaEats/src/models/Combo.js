const { DataTypes } = require('sequelize');
const { sequelize } = require('../config/db');
const Restaurante = require('./Restaurante');

const Combo = sequelize.define('Combo', {
    id: {
        type: DataTypes.INTEGER,
        primaryKey: true,
        autoIncrement: true
    },
    numeroCombo: {
        type: DataTypes.INTEGER,
        allowNull: false,
        validate: {
            min: 1,
            max: 9
        }
    },
    descripcion: {
        type: DataTypes.TEXT,
        allowNull: false
    },
    precio: {
        type: DataTypes.INTEGER,
        allowNull: false
    },
    urlImagen: {
        type: DataTypes.STRING(255)
    },
    idRestaurante: {
        type: DataTypes.INTEGER,
        allowNull: false,
        references: {
            model: Restaurante,
            key: 'id'
        },
        onDelete: 'CASCADE'
    }
}, {
    tableName: 'Combo',
    timestamps: false
});

module.exports = Combo;
