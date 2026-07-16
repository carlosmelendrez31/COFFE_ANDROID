package com.example.clientes_api.data.model


data class ActualizarClienteRequest(
    val nombre: String,
    val edad: Int,
    val fechaNacimiento: String
)