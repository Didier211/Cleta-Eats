const { Sequelize } = require('sequelize');
require('dotenv').config();

// Inicializar Sequelize con los datos de .env
const sequelize = new Sequelize(
    process.env.DB_NAME,
    process.env.DB_USER,
    process.env.DB_PASSWORD,
    {
        host: process.env.DB_HOST,
        port: process.env.DB_PORT,
        dialect: 'mysql',
        dialectOptions: {
            ssl: {
                rejectUnauthorized: false // Para Aiven
            }
        },
        logging: false, // Cambia a console.log si quieres ver las consultas SQL que hace Sequelize por detrás
        // Pool de conexiones: evita saturar el plan gratuito de Aiven
        // cuando varios compañeros corren el servidor al mismo tiempo
        pool: {
            max: 5,       // Máximo 5 conexiones simultáneas
            min: 0,       // Mínimo 0 conexiones en reposo
            acquire: 30000, // Espera máximo 30s para obtener una conexión antes de lanzar error
            idle: 10000    // Cierra conexiones inactivas después de 10s
        }
    }
);

// Función para probar la conexión
const testConnection = async () => {
    try {
        await sequelize.authenticate();
        console.log('¡Conexión a la base de datos MySQL (Aiven) establecida con éxito mediante Sequelize!');
    } catch (error) {
        console.error('Error al conectar con la base de datos:', error.message);
    }
};

module.exports = {
    sequelize,
    testConnection
};
