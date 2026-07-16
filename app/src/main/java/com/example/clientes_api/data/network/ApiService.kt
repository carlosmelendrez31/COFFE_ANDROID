package com.example.clientes_api.data.network
import com.example.clientes_api.data.model.ActualizarProductoRequest
import com.example.clientes_api.data.model.CrearProductoRequest
import com.example.clientes_api.data.model.ActualizarClienteRequest
import com.example.clientes_api.data.model.Cliente
import com.example.clientes_api.data.model.CrearClienteRequest
import com.example.clientes_api.data.model.LoginRequest
import com.example.clientes_api.data.model.LoginResponse
import com.example.clientes_api.data.model.Producto
import retrofit2.Response
import com.example.clientes_api.data.network.ProductoApiService.ResultadoOperacion

import retrofit2.http.*

    interface ApiService {
        @POST("api/Usuario/login")
        suspend fun login(
            @Body request: LoginRequest
        ): LoginResponse

        @GET("api/cliente/clientes")
        suspend fun obtenerClientes(
            @Header("Authorization") token: String
        ): List<Cliente>

        @GET("api/cliente/clientes/{id}")
        suspend fun obtenerClientePorId(
            @Header("Authorization") token: String,
            @Path("id") id: Int
        ): Cliente

        @POST("api/cliente/registro")
        suspend fun crearCliente(
            @Header("Authorization") token: String,
            @Body request: CrearClienteRequest
        ): Any

        @PUT("api/cliente/clientes/{id}")
        suspend fun actualizarCliente(
            @Header("Authorization") token: String,
            @Path("id") id: Int,
            @Body request: ActualizarClienteRequest
        ): Any

        @DELETE("api/cliente/clientes/{id}")
        suspend fun eliminarCliente(
            @Header("Authorization") token: String,
            @Path("id") id: Int
        ): Any


        // OBTENER TODOS LOS PRODUCTOS
        // https://backend-clientes-c9m4.onrender.com/api/Producto
        @GET("api/Producto")
        suspend fun obtenerProductos(): Response<List<Producto>>

        // OBTENER PRODUCTO POR ID
        // https://backend-clientes-c9m4.onrender.com/api/Producto/1
        @GET("api/Producto/{idProducto}")
        suspend fun obtenerProductoPorId(
            @Path("idProducto") idProducto: Int
        ): Response<Producto>

        // ELIMINAR PRODUCTO
        // https://backend-clientes-c9m4.onrender.com/api/Producto/1
        @DELETE("api/Producto/{idProducto}")
        suspend fun eliminarProducto(
            @Path("idProducto") idProducto: Int
        ): Response<ResultadoOperacion>
        @POST("api/Producto")
        suspend fun crearProducto(
            @Body request: CrearProductoRequest
        ): Response<ResultadoOperacion>

        @PUT("api/Producto/{idProducto}")
        suspend fun actualizarProducto(
            @Path("idProducto") idProducto: Int,
            @Body request: ActualizarProductoRequest
        ): Response<ResultadoOperacion>


    }

