package com.example.clientes_api.data.model

data class PedidoDemo(
    val idPedido: Int,
    val cliente: String,
    val producto: String,
    val cantidad: Int,
    val total: Double,
    var estado: String
)