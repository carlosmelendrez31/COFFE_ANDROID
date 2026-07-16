package com.example.clientes_api

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.clientes_api.data.model.LoginRequest
import com.example.clientes_api.data.network.RetrofitInstance
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val etCorreo = findViewById<EditText>(R.id.etCorreo)
        val etContrasena = findViewById<EditText>(R.id.etContrasena)
        val tvResultado = findViewById<TextView>(R.id.tvResultado)

        btnLogin.setOnClickListener {

            val correo = etCorreo.text.toString().trim()
            val contrasena = etContrasena.text.toString().trim()

            if (correo.isEmpty() || contrasena.isEmpty()) {
                tvResultado.visibility = View.VISIBLE
                tvResultado.text = "Ingresa correo y contraseña"
                return@setOnClickListener
            }

            btnLogin.isEnabled = false
            tvResultado.visibility = View.VISIBLE
            tvResultado.text = "Iniciando sesión..."

            lifecycleScope.launch {
                try {
                    val response = RetrofitInstance.api.login(
                        LoginRequest(correo, contrasena)
                    )

                    val rol = response.rol?.trim()?.lowercase()

                    tvResultado.text = "Rol recibido: $rol"

                    val intent = when (rol) {
                        "admin" -> Intent(
                            this@LoginActivity,
                            ProductosActivity::class.java
                        )

                        "cliente" -> Intent(
                            this@LoginActivity,
                            PedidoClienteActivity::class.java
                        )

                        else -> {
                            btnLogin.isEnabled = true
                            tvResultado.text =
                                "Rol inválido o vacío: ${response.rol}"
                            return@launch
                        }
                    }

                    intent.putExtra("token", response.token)
                    intent.putExtra("correo", response.correo)
                    intent.putExtra("rol", response.rol)

                    startActivity(intent)
                    finish()

                } catch (e: Exception) {
                    btnLogin.isEnabled = true
                    tvResultado.visibility = View.VISIBLE
                    tvResultado.text =
                        "Error: ${e.message ?: e.javaClass.simpleName}"

                    e.printStackTrace()
                }
            }
        }
    }
}