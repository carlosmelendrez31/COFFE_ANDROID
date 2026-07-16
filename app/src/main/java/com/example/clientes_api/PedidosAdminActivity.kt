package com.example.clientes_api

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.clientes_api.data.demo.PedidoDemoStore
import com.example.clientes_api.util.NotificacionPedidoHelper
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton

class PedidosAdminActivity : AppCompatActivity() {

    private lateinit var tvEstado: TextView

    private val solicitudNotificaciones =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) {
            // No se necesita acción adicional para esta demostración.
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pedidos_admin)

        tvEstado =
            findViewById(R.id.tvEstadoPedidoAdmin)

        val btnEnProceso =
            findViewById<MaterialButton>(R.id.btnEnProceso)

        val btnTerminado =
            findViewById<MaterialButton>(R.id.btnTerminado)

        val btnFinalizado =
            findViewById<MaterialButton>(R.id.btnFinalizado)

        val bottomNavigation =
            findViewById<BottomNavigationView>(
                R.id.bottomNavigationAdmin
            )

        NotificacionPedidoHelper.crearCanal(this)
        solicitarPermisoNotificaciones()

        mostrarEstado()

        btnEnProceso.setOnClickListener {
            cambiarEstado(PedidoDemoStore.EN_PROCESO)
        }

        btnTerminado.setOnClickListener {
            cambiarEstado(PedidoDemoStore.TERMINADO)
        }

        btnFinalizado.setOnClickListener {
            cambiarEstado(PedidoDemoStore.FINALIZADO)
        }

        bottomNavigation.selectedItemId = R.id.navPedidos

        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {

                R.id.navProductos -> {
                    startActivity(
                        Intent(
                            this,
                            ProductosActivity::class.java
                        )
                    )

                    finish()
                    true
                }

                R.id.navPedidos -> true

                else -> false
            }
        }
    }

    private fun cambiarEstado(nuevoEstado: String) {
        PedidoDemoStore.cambiarEstado(
            this,
            nuevoEstado
        )

        mostrarEstado()

        NotificacionPedidoHelper.mostrarNotificacion(
            this,
            nuevoEstado
        )

        Toast.makeText(
            this,
            "Estado cambiado a: $nuevoEstado",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun mostrarEstado() {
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