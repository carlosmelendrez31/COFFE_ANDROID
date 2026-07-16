package com.example.clientes_api.data.model

data class CrearClienteRequest(
    val nombre: String,
    val edad: Int,
    val fechaNacimiento: String
)