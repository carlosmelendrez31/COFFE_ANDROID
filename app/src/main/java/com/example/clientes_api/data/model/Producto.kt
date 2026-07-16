package com.example.clientes_api.data.model

data class Producto(
    val id_producto: Int,
    val nombre: String,
    val descripcion: String?,
    val categoria: String,
    val precio: Double,
    val stock: Int,
    val imagen_url: String?,
    val activo: Boolean
)