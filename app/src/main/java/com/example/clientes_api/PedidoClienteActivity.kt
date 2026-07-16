package com.example.clientes_api

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.clientes_api.data.demo.PedidoDemoStore
import com.example.clientes_api.util.NotificacionPedidoHelper
import com.google.android.material.button.MaterialButton

class PedidoClienteActivity : AppCompatActivity() {

    private lateinit var tvEstado: TextView

    private val solicitudNotificaciones =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) {
            // El resultado puede ignorarse para esta demostración.
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pedido_cliente)

        tvEstado =
            findViewById(R.id.tvEstadoPedidoCliente)

        val btnActualizar =
            findViewById<MaterialButton>(
                R.id.btnActualizarEstadoCliente
            )

        NotificacionPedidoHelper.crearCanal(this)
        solicitarPermisoNotificaciones()

        btnActualizar.setOnClickListener {
            mostrarEstadoActual()
        }

        mostrarEstadoActual()
    }

    override fun onResume() {
        super.onResume()
        mostrarEstadoActual()
    }

    private fun mostrarEstadoActual() {
        tvEstado.text =
            PedidoDemoStore.obtenerEstado(this)
    }

    private fun solicitarPermisoNotificaciones() {
        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.TIRAMISU
        ) {
            val permisoConcedido =
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED

            if (!permisoConcedido) {
                solicitudNotificaciones.launch(
                    Manifest.permission.POST_NOTIFICATIONS
                )
            }
        }
    }
}