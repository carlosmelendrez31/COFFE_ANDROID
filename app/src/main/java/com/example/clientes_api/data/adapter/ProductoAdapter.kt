package com.example.clientes_api.data.adapter



import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.clientes_api.R
import com.example.clientes_api.data.model.Producto
import java.text.NumberFormat
import java.util.Locale

class ProductoAdapter(
    private var productos: List<Producto>,
    private val onEditarClick: (Producto) -> Unit,
    private val onEliminarClick: (Producto) -> Unit
) : RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder>() {

    class ProductoViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {

        val imgProducto: ImageView =
            view.findViewById(R.id.imgProducto)

        val tvNombre: TextView =
            view.findViewById(R.id.tvNombreProducto)

        val tvCategoria: TextView =
            view.findViewById(R.id.tvCategoriaProducto)

        val tvDescripcion: TextView =
            view.findViewById(R.id.tvDescripcionProducto)

        val tvPrecio: TextView =
            view.findViewById(R.id.tvPrecioProducto)

        val tvStock: TextView =
            view.findViewById(R.id.tvStockProducto)

        val btnEditar: Button =
            view.findViewById(R.id.btnEditarProducto)

        val btnEliminar: Button =
            view.findViewById(R.id.btnEliminarProducto)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ProductoViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_producto, parent, false)

        return ProductoViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ProductoViewHolder,
        position: Int
    ) {
        val producto = productos[position]

        holder.tvNombre.text = producto.nombre
        holder.tvCategoria.text = producto.categoria

        holder.tvDescripcion.text =
            producto.descripcion ?: "Sin descripción"

        val formatoMoneda =
            NumberFormat.getCurrencyInstance(
                Locale("es", "MX")
            )

        holder.tvPrecio.text =
            formatoMoneda.format(producto.precio)

        holder.tvStock.text =
            "${producto.stock} disponibles"

        Glide.with(holder.itemView.context)
            .load(producto.imagen_url)
            .placeholder(R.drawable.ic_cafeteria)
            .error(R.drawable.ic_cafeteria)
            .into(holder.imgProducto)

        holder.btnEditar.setOnClickListener {
            onEditarClick(producto)
        }

        holder.btnEliminar.setOnClickListener {
            onEliminarClick(producto)
        }
    }

    override fun getItemCount(): Int {
        return productos.size
    }

    fun actualizarLista(nuevaLista: List<Producto>) {
        productos = nuevaLista
        notifyDataSetChanged()
    }
}