// Archivo: src/index.js
const express = require('express');
const cors = require('cors');
require('dotenv').config(); // Carga las variables del archivo .env

// Inicializamos la aplicación de Express
const app = express();

// Configuraciones intermedias (Middlewares)
app.use(cors()); // Permite que otros puertos (como tu frontend en React) se conecten
app.use(express.json()); // Permite que el servidor entienda datos en formato JSON

// Middleware para debug: Loguea todas las peticiones que entran al servidor
app.use((req, res, next) => {
    console.log(`[DEBUG] ${req.method} ${req.url}`);
    next();
});

// Ruta de prueba básica
app.get('/', (req, res) => {
    res.send('¡El servidor de CletaEats está en línea y listo para recibir peticiones!');
});

// Importamos y montamos las rutas de la API
const adminRoutes = require('./routes/adminRoutes');
const authRoutes = require('./routes/authRoutes');
const clienteRoutes = require('./routes/clienteRoutes');
const repartidorRoutes = require('./routes/repartidorRoutes');
const restauranteRoutes = require('./routes/restauranteRoutes');
const comboRoutes = require('./routes/comboRoutes');
const pedidoRoutes = require('./routes/pedidoRoutes');
const quejaRoutes = require('./routes/quejaRoutes');

app.use('/api/admin', adminRoutes);           // Login/Register del Admin (web)
app.use('/api/auth', authRoutes);             // Login unificado (app móvil)
app.use('/api/cliente', clienteRoutes);       // Register del Cliente (app móvil)
app.use('/api/repartidor', repartidorRoutes); // Register del Repartidor (app móvil)
app.use('/api/restaurante', restauranteRoutes);
app.use('/api/combo', comboRoutes);
app.use('/api/pedido', pedidoRoutes);
app.use('/api/queja', quejaRoutes);

// Definimos el puerto 
const PORT = process.env.PORT || 3000;

// Importamos la configuración de la base de datos y los modelos
const { sequelize, testConnection } = require('./config/db');
require('./models'); // Inicializa los modelos y sus relaciones

// Arrancamos el servidor
app.listen(PORT, '0.0.0.0', async () => {
    console.log(`Servidor corriendo exitosamente en el puerto ${PORT} (0.0.0.0)`);
    // Probamos la conexión a la base de datos
    await testConnection();
    
    // Sincronizamos las tablas con la base de datos
    try {
        await sequelize.sync({ alter: true }); // Esto crea/modifica las tablas si no existen
        console.log('Tablas sincronizadas con éxito.');
    } catch (error) {
        console.error('Error al sincronizar las tablas:', error.message);
    }
});