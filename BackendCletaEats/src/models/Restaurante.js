const { DataTypes } = require('sequelize');
const { sequelize } = require('../config/db');

const Restaurante = sequelize.define('Restaurante', {
    id: {
        type: DataTypes.INTEGER,
        primaryKey: true,
        autoIncrement: true
    },
    nombre: {
        type: DataTypes.STRING(100),
        allowNull: false
    },
    cedulaJuridica: {
        type: DataTypes.STRING(50),
        allowNull: false,
        unique: true
    },
    direccion: {
        type: DataTypes.TEXT,
        allowNull: false
    },
    tipoComida: {
        type: DataTypes.ENUM('China', 'Rapida', 'Saludable', 'Otros'),
        allowNull: false
    },
    latitud: {
        type: DataTypes.DOUBLE,
        allowNull: true
    },
    longitud: {
        type: DataTypes.DOUBLE,
        allowNull: true
    }
}, {
    tableName: 'Restaurante',
    timestamps: false
});

module.exports = Restaurante;
