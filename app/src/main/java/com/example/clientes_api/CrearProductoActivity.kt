package com.example.clientes_api

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.clientes_api.data.model.CrearProductoRequest
import com.example.clientes_api.data.network.RetrofitInstance
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class CrearProductoActivity : AppCompatActivity() {

    private lateinit var etNombre: TextInputEditText
    private lateinit var etDescripcion: TextInputEditText
    private lateinit var etCategoria: TextInputEditText
    private lateinit var etPrecio: TextInputEditText
    private lateinit var etStock: TextInputEditText
    private lateinit var etImagen: TextInputEditText
    private lateinit var btnGuardar: MaterialButton
    private lateinit var progressCrear: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crear_producto)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarCrear)

        etNombre = findViewById(R.id.etNombreCrear)
        etDescripcion = findViewById(R.id.etDescripcionCrear)
        etCategoria = findViewById(R.id.etCategoriaCrear)
        etPrecio = findViewById(R.id.etPrecioCrear)
        etStock = findViewById(R.id.etStockCrear)
        etImagen = findViewById(R.id.etImagenCrear)
        btnGuardar = findViewById(R.id.btnGuardarProducto)
        progressCrear = findViewById(R.id.progressCrear)

        toolbar.setNavigationOnClickListener {
            finish()
        }

        btnGuardar.setOnClickListener {
            crearProducto()
        }
    }

    private fun crearProducto() {
        val nombre = etNombre.text.toString().trim()
        val descripcion = etDescripcion.text.toString().trim()
        val categoria = etCategoria.text.toString().trim()
        val precioTexto = etPrecio.text.toString().trim()
        val stockTexto = etStock.text.toString().trim()
        val imagenUrl = etImagen.text.toString().trim()

        if (nombre.isEmpty()) {
            etNombre.error = "Ingresa el nombre"
            return
        }

        if (categoria.isEmpty()) {
            etCategoria.error = "Ingresa la categoría"
            return
        }

        val precio = precioTexto.toDoubleOrNull()

        if (precio == null || precio <= 0) {
            etPrecio.error = "Ingresa un precio válido"
            return
        }

        val stock = stockTexto.toIntOrNull()

        if (stock == null || stock < 0) {
            etStock.error = "Ingresa un stock válido"
            return
        }

        val request = CrearProductoRequest(
            nombre = nombre,
            descripcion = descripcion.ifBlank { null },
            categoria = categoria,
            precio = precio,
            stock = stock,
            imagenUrl = imagenUrl.ifBlank { null }
        )

        lifecycleScope.launch {
            try {
                mostrarCarga(true)

                val response =
                    RetrofitInstance.api.crearProducto(request)

                if (response.isSuccessful) {
                    val resultado = response.body()

                    Toast.makeText(
                        this@CrearProductoActivity,
                        resultado?.mensaje ?: "Producto creado",
                        Toast.LENGTH_LONG
                    ).show()

                    finish()
                } else {
                    Toast.makeText(
                        this@CrearProductoActivity,
                        "No se pudo crear. Código ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@CrearProductoActivity,
                    "Error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                mostrarCarga(false)
            }
        }
    }

    private fun mostrarCarga(cargando: Boolean) {
        progressCrear.visibility =
            if (cargando) View.VISIBLE else View.GONE

        btnGuardar.isEnabled = !cargando
    }
}