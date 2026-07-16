package com.example.clientes_api.data.demo

import android.content.Context

object PedidoDemoStore {

    private const val PREFERENCIAS = "pedido_demo"
    private const val CLAVE_ESTADO = "estado_pedido"

    const val EN_PROCESO = "En proceso"
    const val TERMINADO = "Terminado"
    const val FINALIZADO = "Finalizado"

    fun obtenerEstado(context: Context): String {
        val preferences = context.getSharedPreferences(
            PREFERENCIAS,
            Context.MODE_PRIVATE
        )

        return preferences.getString(
            CLAVE_ESTADO,
            EN_PROCESO
        ) ?: EN_PROCESO
    }

    fun cambiarEstado(
        context: Context,
        nuevoEstado: String
    ) {
        context.getSharedPreferences(
            PREFERENCIAS,
            Context.MODE_PRIVATE
        ).edit()
            .putString(CLAVE_ESTADO, nuevoEstado)
            .apply()
    }
}