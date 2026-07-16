package com.example.clientes_api.data.network
import com.example.clientes_api.data.model.Producto
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Path

interface ProductoApiService {

    @GET("api/Producto")
    suspend fun obtenerProductos(): Response<List<Producto>>

    @DELETE("api/Producto/{idProducto}")
    suspend fun eliminarProducto(
        @Path("idProducto") idProducto: Int
    ): Response<ResultadoOperacion>

    data class ResultadoOperacion(
        val id_producto: Int,
        val mensaje: String,
        val exito: Boolean
    )
}