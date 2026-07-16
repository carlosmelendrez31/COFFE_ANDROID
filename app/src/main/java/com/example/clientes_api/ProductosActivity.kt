package com.example.clientes_api

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.clientes_api.data.adapter.ProductoAdapter
import com.example.clientes_api.data.model.Producto
import com.example.clientes_api.data.network.RetrofitInstance
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class ProductosActivity : AppCompatActivity() {

    private lateinit var rvProductos: RecyclerView
    private lateinit var adapter: ProductoAdapter
    private lateinit var progressProductos: ProgressBar
    private lateinit var tvSinProductos: TextView
    private lateinit var btnAgregarProducto: MaterialButton
    private lateinit var bottomNavigationAdmin: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_productos)

        rvProductos = findViewById(R.id.rvProductos)
        progressProductos = findViewById(R.id.progressProductos)
        tvSinProductos = findViewById(R.id.tvSinProductos)
        btnAgregarProducto = findViewById(R.id.btnAgregarProducto)
        bottomNavigationAdmin = findViewById(R.id.bottomNavigationAdmin)

        configurarRecyclerView()
        configurarNavegacionInferior()

        btnAgregarProducto.setOnClickListener {
            val intent = Intent(
                this,
                CrearProductoActivity::class.java
            )

            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        cargarProductos()
    }

    private fun configurarRecyclerView() {
        adapter = ProductoAdapter(
            productos = emptyList(),
            onEditarClick = { producto ->
                abrirEdicion(producto)
            },
            onEliminarClick = { producto ->
                confirmarEliminacion(producto)
            }
        )

        rvProductos.layoutManager = LinearLayoutManager(this)
        rvProductos.adapter = adapter
    }

    private fun configurarNavegacionInferior() {
        bottomNavigationAdmin.selectedItemId = R.id.navProductos

        bottomNavigationAdmin.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navProductos -> true

                R.id.navPedidos -> {
                    val intent = Intent(
                        this,
                        PedidosAdminActivity::class.java
                    )

                    startActivity(intent)
                    finish()
                    true
                }

                else -> false
            }
        }
    }

    private fun cargarProductos() {
        lifecycleScope.launch {
            progressProductos.visibility = View.VISIBLE
            tvSinProductos.visibility = View.GONE

            try {
                val response =
                    RetrofitInstance.api.obtenerProductos()

                if (response.isSuccessful) {
                    val productos: List<Producto> =
                        response.body() ?: emptyList()

                    adapter.actualizarLista(productos)

                    tvSinProductos.visibility =
                        if (productos.isEmpty()) {
                            View.VISIBLE
                        } else {
                            View.GONE
                        }
                } else {
                    Toast.makeText(
                        this@ProductosActivity,
                        "Error ${response.code()}: ${response.message()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@ProductosActivity,
                    "Error de conexión: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                progressProductos.visibility = View.GONE
            }
        }
    }

    private fun abrirEdicion(producto: Producto) {
        val intent = Intent(
            this,
            EditarProductoActivity::class.java
        )

        intent.putExtra(
            "id_producto",
            producto.id_producto
        )

        startActivity(intent)
    }

    private fun confirmarEliminacion(producto: Producto) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar producto")
            .setMessage(
                "¿Deseas eliminar ${producto.nombre}?"
            )
            .setPositiveButton("Eliminar") { _, _ ->
                eliminarProducto(producto.id_producto)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun eliminarProducto(idProducto: Int) {
        lifecycleScope.launch {
            try {
                val response =
                    RetrofitInstance.api.eliminarProducto(
                        idProducto
                    )

                if (response.isSuccessful) {
                    val resultado = response.body()

                    Toast.makeText(
                        this@ProductosActivity,
                        resultado?.mensaje
                            ?: "Producto eliminado",
                        Toast.LENGTH_SHORT
                    ).show()

                    cargarProductos()
                } else {
                    Toast.makeText(
                        this@ProductosActivity,
                        "No se pudo eliminar. Código: ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@ProductosActivity,
                    "Error de conexión: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}