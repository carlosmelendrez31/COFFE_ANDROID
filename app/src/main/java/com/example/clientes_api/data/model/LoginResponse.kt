package com.example.clientes_api.data.model

data class LoginResponse(
    val token: String,
    val correo: String,
    val rol: String,
)
