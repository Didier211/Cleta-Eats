const Admin = require('./Admin');
const Cliente = require('./Cliente');
const Repartidor = require('./Repartidor');
const Restaurante = require('./Restaurante');
const Combo = require('./Combo');
const Pedido = require('./Pedido');
const DetallePedido = require('./DetallePedido');
const Queja = require('./Queja');

// ==========================================
// DEFINICIÓN DE RELACIONES ENTRE TABLAS
// ==========================================

// Restaurante <-> Combo (1 a Muchos)
Restaurante.hasMany(Combo, { foreignKey: 'idRestaurante', onDelete: 'CASCADE' });
Combo.belongsTo(Restaurante, { foreignKey: 'idRestaurante' });

// Cliente <-> Pedido (1 a Muchos)
Cliente.hasMany(Pedido, { foreignKey: 'idCliente' });
Pedido.belongsTo(Cliente, { foreignKey: 'idCliente' });

// Restaurante <-> Pedido (1 a Muchos)
Restaurante.hasMany(Pedido, { foreignKey: 'idRestaurante' });
Pedido.belongsTo(Restaurante, { foreignKey: 'idRestaurante' });

// Repartidor <-> Pedido (1 a Muchos)
Repartidor.hasMany(Pedido, { foreignKey: 'idRepartidor' });
Pedido.belongsTo(Repartidor, { foreignKey: 'idRepartidor' });

// Pedido <-> DetallePedido (1 a Muchos)
Pedido.hasMany(DetallePedido, { foreignKey: 'idPedido', onDelete: 'CASCADE' });
DetallePedido.belongsTo(Pedido, { foreignKey: 'idPedido' });

// Combo <-> DetallePedido (1 a Muchos)
Combo.hasMany(DetallePedido, { foreignKey: 'idCombo' });
DetallePedido.belongsTo(Combo, { foreignKey: 'idCombo' });

// Repartidor <-> Queja (1 a Muchos)
Repartidor.hasMany(Queja, { foreignKey: 'idRepartidor' });
Queja.belongsTo(Repartidor, { foreignKey: 'idRepartidor' });

// Cliente <-> Queja (1 a Muchos)
Cliente.hasMany(Queja, { foreignKey: 'idCliente' });
Queja.belongsTo(Cliente, { foreignKey: 'idCliente' });

// Pedido <-> Queja (1 a Muchos)
Pedido.hasMany(Queja, { foreignKey: 'idPedido' });
Queja.belongsTo(Pedido, { foreignKey: 'idPedido' });

module.exports = {
    Admin,
    Cliente,
    Repartidor,
    Restaurante,
    Combo,
    Pedido,
    DetallePedido,
    Queja
};
