package com.una.cletaeats.utils

enum class StorageMode(val label: String, val descripcion: String) {
    REMOTE("CletaEats", "Modo principal para clientes y repartidores. Requiere conexión a internet."),
    LOCAL("CletaOffline", "Guarda tus pedidos sin necesitar internet. Ideal para usar sin conexión."),
    CLOUD("CletaCloud", "Guarda localmente y sincroniza automáticamente con la nube cuando hay internet.")
}
