package com.una.cletaeats.utils

/**
 * Constantes globales del proyecto CletaEats
 */
object Constants {
    // Roles de usuario
    const val ROLE_CLIENTE = "cliente"
    const val ROLE_REPARTIDOR = "repartidor"

    // Estados de Pedido
    const val ESTADO_PREPARACION = "en preparación"
    const val ESTADO_CAMINO = "en camino"
    const val ESTADO_ENTREGADO = "entregado"

    // Configuración de red
    const val BASE_URL = "https://backendcletaeats.onrender.com/"
    const val NETWORK_TIMEOUT = 30L
}
