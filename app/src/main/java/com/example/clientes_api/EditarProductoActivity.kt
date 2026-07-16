package com.example.clientes_api

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.clientes_api.data.model.ActualizarProductoRequest
import com.example.clientes_api.data.model.Producto
import com.example.clientes_api.data.network.RetrofitInstance
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class EditarProductoActivity : AppCompatActivity() {

    private var idProducto: Int = 0

    private lateinit var etNombre: TextInputEditText
    private lateinit var etDescripcion: TextInputEditText
    private lateinit var etCategoria: TextInputEditText
    private lateinit var etPrecio: TextInputEditText
    private lateinit var etStock: TextInputEditText
    private lateinit var etImagen: TextInputEditText
    private lateinit var switchActivo: SwitchMaterial
    private lateinit var btnActualizar: MaterialButton
    private lateinit var progressEditar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_editar_producto)

        idProducto = intent.getIntExtra("id_producto", 0)

        if (idProducto <= 0) {
            Toast.makeText(
                this,
                "ID de producto inválido",
                Toast.LENGTH_LONG
            ).show()

            finish()
            return
        }

        val toolbar =
            findViewById<MaterialToolbar>(R.id.toolbarEditar)

        etNombre = findViewById(R.id.etNombreEditar)
        etDescripcion = findViewById(R.id.etDescripcionEditar)
        etCategoria = findViewById(R.id.etCategoriaEditar)
        etPrecio = findViewById(R.id.etPrecioEditar)
        etStock = findViewById(R.id.etStockEditar)
        etImagen = findViewById(R.id.etImagenEditar)
        switchActivo = findViewById(R.id.switchActivoEditar)
        btnActualizar = findViewById(R.id.btnEditarProducto)
        progressEditar = findViewById(R.id.progressEditar)

        toolbar.setNavigationOnClickListener {
            finish()
        }

        btnActualizar.setOnClickListener {
            actualizarProducto()
        }

        cargarProducto()
    }

    private fun cargarProducto() {
        lifecycleScope.launch {
            try {
                mostrarCarga(true)

                val response =
                    RetrofitInstance.api.obtenerProductoPorId(idProducto)

                if (response.isSuccessful) {
                    val producto = response.body()

                    if (producto != null) {
                        mostrarProducto(producto)
                    } else {
                        Toast.makeText(
                            this@EditarProductoActivity,
                            "Producto no encontrado",
                            Toast.LENGTH_LONG
                        ).show()

                        finish()
                    }
                } else {
                    Toast.makeText(
                        this@EditarProductoActivity,
                        "Error al cargar: ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@EditarProductoActivity,
                    "Error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                mostrarCarga(false)
            }
        }
    }

    private fun mostrarProducto(producto: Producto) {
        etNombre.setText(producto.nombre)
        etDescripcion.setText(producto.descripcion.orEmpty())
        etCategoria.setText(producto.categoria)
        etPrecio.setText(producto.precio.toString())
        etStock.setText(producto.stock.toString())
        etImagen.setText(producto.imagen_url.orEmpty())
        switchActivo.isChecked = producto.activo
    }

    private fun actualizarProducto() {
        val nombre = etNombre.text.toString().trim()
        val descripcion = etDescripcion.text.toString().trim()
        val categoria = etCategoria.text.toString().trim()
        val precio = etPrecio.text.toString().toDoubleOrNull()
        val stock = etStock.text.toString().toIntOrNull()
        val imagenUrl = etImagen.text.toString().trim()

        if (nombre.isEmpty()) {
            etNombre.error = "Ingresa el nombre"
            return
        }

        if (categoria.isEmpty()) {
            etCategoria.error = "Ingresa la categoría"
            return
        }

        if (precio == null || precio <= 0) {
            etPrecio.error = "Precio inválido"
            return
        }

        if (stock == null || stock < 0) {
            etStock.error = "Stock inválido"
            return
        }

        val request = ActualizarProductoRequest(
            nombre = nombre,
            descripcion = descripcion.ifBlank { null },
            categoria = categoria,
            precio = precio,
            stock = stock,
            imagenUrl = imagenUrl.ifBlank { null },
            activo = switchActivo.isChecked
        )

        lifecycleScope.launch {
            try {
                mostrarCarga(true)

                val response =
                    RetrofitInstance.api.actualizarProducto(
                        idProducto,
                        request
                    )

                if (response.isSuccessful) {
                    Toast.makeText(
                        this@EditarProductoActivity,
                        response.body()?.mensaje
                            ?: "Producto actualizado",
                        Toast.LENGTH_LONG
                    ).show()

                    finish()
                } else {
                    Toast.makeText(
                        this@EditarProductoActivity,
                        "No se pudo actualizar: ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this@EditarProductoActivity,
                    "Error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                mostrarCarga(false)
            }
        }
    }

    private fun mostrarCarga(cargando: Boolean) {
        progressEditar.visibility =
            if (cargando) View.VISIBLE else View.GONE

        btnActualizar.isEnabled = !cargando
    }
}