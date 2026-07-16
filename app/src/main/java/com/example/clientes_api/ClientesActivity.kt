package com.example.clientes_api
import android.app.DatePickerDialog
import java.util.Calendar
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.clientes_api.data.model.ActualizarClienteRequest
import com.example.clientes_api.data.model.CrearClienteRequest
import com.example.clientes_api.data.network.RetrofitInstance
import kotlinx.coroutines.launch

class ClientesActivity : AppCompatActivity() {

    private var token = ""
    private var clienteIdSeleccionado: Int? = null

    private lateinit var etClave: EditText
    private lateinit var etNombre: EditText
    private lateinit var etEdad: EditText
    private lateinit var etFecha: EditText
    private lateinit var btnNuevo: Button
    private lateinit var btnGuardar: Button
    private lateinit var btnEliminar: Button
    private lateinit var listView: ListView

    private var clientes = listOf<com.example.clientes_api.data.model.Cliente>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_clientes)

        token = intent.getStringExtra("token") ?: ""

        etClave = findViewById(R.id.etClave)
        etNombre = findViewById(R.id.etNombre)
        etEdad = findViewById(R.id.etEdad)
        etFecha = findViewById(R.id.etFecha)
        btnNuevo = findViewById(R.id.btnNuevo)
        btnGuardar = findViewById(R.id.btnGuardar)
        btnEliminar = findViewById(R.id.btnEliminar)
        listView = findViewById(R.id.listViewClientes)
        etFecha.setOnClickListener {
            mostrarDatePicker()
        }

        cargarClientes()

        btnNuevo.setOnClickListener {
            limpiarCampos()
        }

        btnGuardar.setOnClickListener {
            val id = clienteIdSeleccionado
            if (id == null) {
                crearCliente()
            } else {
                actualizarCliente(id)
            }
        }

        btnEliminar.setOnClickListener {
            clienteIdSeleccionado?.let { eliminarCliente(it) }
        }

        listView.setOnItemClickListener { _, _, position, _ ->
            val cliente = clientes[position]
            clienteIdSeleccionado = cliente.id

            etClave.setText(cliente.id.toString())
            etNombre.setText(cliente.nombre)
            etEdad.setText(cliente.edad.toString())
            etFecha.setText(cliente.fechaNacimiento)
        }
    }

    // -------------------------
    // VALIDACIONES
    // -------------------------

    private fun validarCampos(): Boolean {
        val nombre = etNombre.text.toString().trim()
        val edadStr = etEdad.text.toString().trim()
        val fecha = etFecha.text.toString().trim()

        if (nombre.isEmpty()) {
            toast("Nombre requerido")
            return false
        }

        if (edadStr.isEmpty()) {
            toast("Edad requerida")
            return false
        }

        val edad = edadStr.toIntOrNull()
        if (edad == null || edad <= 0) {
            toast("Edad inválida")
            return false
        }

        if (fecha.isEmpty()) {
            toast("Fecha requerida (YYYY-MM-DD)")
            return false
        }

        return true
    }

    // -------------------------
    // CRUD
    // -------------------------

    private fun cargarClientes() {
        lifecycleScope.launch {
            try {
                clientes = RetrofitInstance.api.obtenerClientes("Bearer $token")

                val items = clientes.map {
                    "${it.id.toString().padStart(4, '0')}    ${it.nombre}"
                }

                listView.adapter = ArrayAdapter(
                    this@ClientesActivity,
                    android.R.layout.simple_list_item_1,
                    items
                )

            } catch (e: Exception) {
                toast("Error: ${e.message}")
            }
        }
    }

    private fun crearCliente() {
        if (!validarCampos()) return

        lifecycleScope.launch {
            try {
                RetrofitInstance.api.crearCliente(
                    "Bearer $token",
                    CrearClienteRequest(
                        nombre = etNombre.text.toString().trim(),
                        edad = etEdad.text.toString().trim().toInt(),
                        fechaNacimiento = etFecha.text.toString().trim()
                    )
                )

                toast("Cliente creado")
                limpiarCampos()
                cargarClientes()

            } catch (e: Exception) {
                toast("Error: ${e.message}")
            }
        }
    }

    private fun actualizarCliente(id: Int) {
        if (!validarCampos()) return

        lifecycleScope.launch {
            try {
                RetrofitInstance.api.actualizarCliente(
                    "Bearer $token",
                    id,
                    ActualizarClienteRequest(
                        nombre = etNombre.text.toString().trim(),
                        edad = etEdad.text.toString().trim().toInt(),
                        fechaNacimiento = etFecha.text.toString().trim()
                    )
                )

                toast("Cliente actualizado")
                limpiarCampos()
                cargarClientes()

            } catch (e: Exception) {
                toast("Error: ${e.message}")
            }
        }
    }

    private fun eliminarCliente(id: Int) {
        lifecycleScope.launch {
            try {
                RetrofitInstance.api.eliminarCliente("Bearer $token", id)

                toast("Cliente eliminado")
                limpiarCampos()
                cargarClientes()

            } catch (e: Exception) {
                toast("Error: ${e.message}")
            }
        }
    }

    // -------------------------
    // UTIL
    // -------------------------

    private fun limpiarCampos() {
        clienteIdSeleccionado = null
        etClave.setText("")
        etNombre.setText("")
        etEdad.setText("")
        etFecha.setText("")
    }

    private fun toast(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }
    private fun mostrarDatePicker() {
        val calendar = Calendar.getInstance()

        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePicker = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->

                // FORMATO YYYY-MM-DD (IMPORTANTE)
                val fecha = String.format(
                    "%04d-%02d-%02d",
                    selectedYear,
                    selectedMonth + 1,
                    selectedDay
                )

                etFecha.setText(fecha)
            },
            year,
            month,
            day
        )

        datePicker.show()
    }
}