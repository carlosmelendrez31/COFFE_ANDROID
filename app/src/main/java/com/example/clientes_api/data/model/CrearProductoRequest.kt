package com.example.clientes_api.data.model

data class CrearProductoRequest(
    val nombre: String,
    val descripcion: String?,
    val categoria: String,
    val precio: Double,
    val stock: Int,
    val imagenUrl: String?
)