package com.example.xamppmysql

import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import org.json.JSONArray
import org.json.JSONObject
import android.content.Intent

import java.net.URLEncoder
import java.nio.charset.StandardCharsets

// Modelo de datos para items del carrito
data class ItemCarrito(
    val idProducto: Int,
    val nombreProducto: String,
    val precioUnitario: Double,
    var cantidad: Int
) {
    fun subtotal(): Double = precioUnitario * cantidad
}

class MainActivity6 : AppCompatActivity() {

    private lateinit var layoutCrud: LinearLayout
    private lateinit var tvIpActual: TextView
    private lateinit var tvTotalCompra: TextView
    private lateinit var containerCarrito: LinearLayout
    private lateinit var scrollCarrito: ScrollView
    private lateinit var tvMensajeVacio: TextView
    private lateinit var fabAgregar: FloatingActionButton
    private lateinit var btnFinalizarCompra: Button

    private val itemsCarrito = mutableListOf<ItemCarrito>()
    private lateinit var queue: RequestQueue
    private var baseUrl = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main6)

        inicializarVistas()
        configurarListeners()

        val baseUrlRecibida = intent.getStringExtra("IP_SERVIDOR")
        if (baseUrlRecibida != null) {
            baseUrl = baseUrlRecibida
        }

        tvIpActual.text = "Conectado a: $baseUrl"
        queue = Volley.newRequestQueue(this)

        layoutCrud.visibility = View.VISIBLE
        actualizarUI()
    }

    private fun inicializarVistas() {
        layoutCrud = findViewById(R.id.layoutCrud)
        tvIpActual = findViewById(R.id.tvIpActual)
        tvTotalCompra = findViewById(R.id.tvTotalCompra)
        containerCarrito = findViewById(R.id.containerCarrito)
        scrollCarrito = findViewById(R.id.scrollCarrito)
        tvMensajeVacio = findViewById(R.id.tvMensajeVacio)
        fabAgregar = findViewById(R.id.fabAgregar)
        btnFinalizarCompra = findViewById(R.id.btnFinalizarCompra)
    }

    private fun configurarListeners() {
        fabAgregar.setOnClickListener { mostrarDialogAgregarProducto() }

        findViewById<Button>(R.id.btnIrVolver).setOnClickListener {
            finish()
        }

        btnFinalizarCompra.setOnClickListener {
            confirmarFinalizarCompra()
        }
    }

    private fun calcularTotal(): Double {
        return itemsCarrito.sumOf { it.subtotal() }
    }

    private fun actualizarUI() {
        containerCarrito.removeAllViews()

        if (itemsCarrito.isEmpty()) {
            scrollCarrito.visibility = View.GONE
            tvMensajeVacio.visibility = View.VISIBLE
            btnFinalizarCompra.isEnabled = false
            tvTotalCompra.text = "Total: $0.00"
        } else {
            scrollCarrito.visibility = View.VISIBLE
            tvMensajeVacio.visibility = View.GONE
            btnFinalizarCompra.isEnabled = true

            itemsCarrito.forEach { item ->
                containerCarrito.addView(crearItemCarrito(item))
            }

            val total = calcularTotal()
            tvTotalCompra.text = String.format("Total: $%.2f", total)
        }
    }

    private fun crearItemCarrito(item: ItemCarrito): View {
        val cardView = CardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(16, 8, 16, 8) }
            radius = 16f
            cardElevation = 4f
            setCardBackgroundColor(Color.WHITE)
        }

        val mainLayout = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            orientation = LinearLayout.HORIZONTAL
            setPadding(32, 32, 32, 32)
            gravity = Gravity.CENTER_VERTICAL
        }

        val infoLayout = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            orientation = LinearLayout.VERTICAL
        }

        val tvNombre = TextView(this).apply {
            text = item.nombreProducto
            textSize = 18f
            setTextColor(Color.BLACK)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val tvPrecio = TextView(this).apply {
            text = String.format("Precio unitario: $%.2f", item.precioUnitario)
            textSize = 14f
            setTextColor(Color.parseColor("#4CAF50"))
            setPadding(0, 8, 0, 0)
        }

        val tvCantidad = TextView(this).apply {
            text = "Cantidad: ${item.cantidad}"
            textSize = 14f
            setTextColor(Color.parseColor("#666666"))
            setPadding(0, 4, 0, 0)
        }

        val tvSubtotal = TextView(this).apply {
            text = String.format("Subtotal: $%.2f", item.subtotal())
            textSize = 16f
            setTextColor(Color.parseColor("#FF5722"))
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 8, 0, 0)
        }

        infoLayout.addView(tvNombre)
        infoLayout.addView(tvPrecio)
        infoLayout.addView(tvCantidad)
        infoLayout.addView(tvSubtotal)

        val botonesLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.END
        }

        val btnEditar = Button(this).apply {
            text = "✏️ Editar"
            textSize = 12f
            layoutParams = LinearLayout.LayoutParams(220, 100).apply {
                setMargins(0, 0, 0, 16)
            }
            setOnClickListener { mostrarDialogEditarCantidad(item) }
        }

        val btnEliminar = Button(this).apply {
            text = "🗑️ Eliminar"
            textSize = 12f
            layoutParams = LinearLayout.LayoutParams(220, 100)
            setTextColor(Color.parseColor("#F44336"))
            setOnClickListener {
                itemsCarrito.remove(item)
                actualizarUI()
                Toast.makeText(this@MainActivity6, "Producto eliminado", Toast.LENGTH_SHORT).show()
            }
        }

        botonesLayout.addView(btnEditar)
        botonesLayout.addView(btnEliminar)

        mainLayout.addView(infoLayout)
        mainLayout.addView(botonesLayout)
        cardView.addView(mainLayout)

        return cardView
    }

    private fun mostrarDialogAgregarProducto() {
        val dialogLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }

        val tvTitulo = TextView(this).apply {
            text = "🛒 Agregar al Carrito"
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 40)
        }

        val tvProducto = TextView(this).apply {
            text = "Selecciona un producto:"
            setPadding(0, 0, 0, 10)
        }

        val spinnerProducto = Spinner(this)
        val listaProductos = mutableListOf<Triple<Int, String, Double>>() // ID, nombre, precio
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, mutableListOf<String>())
        spinnerProducto.adapter = adapter

        val layoutCantidad = TextInputLayout(this).apply {
            hint = "Cantidad"
            setPadding(0, 20, 0, 0)
        }
        val etCantidad = TextInputEditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        layoutCantidad.addView(etCantidad)

        dialogLayout.addView(tvTitulo)
        dialogLayout.addView(tvProducto)
        dialogLayout.addView(spinnerProducto)
        dialogLayout.addView(layoutCantidad)

        // Cargar productos
        val url = "${baseUrl}/producto/listarproductosjson.php"
        val request = StringRequest(Request.Method.GET, url,
            { response ->
                try {
                    val jsonArray = JSONArray(response)
                    listaProductos.clear()
                    adapter.clear()

                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        val id = obj.getInt("id")
                        val nombre = obj.getString("nombre")
                        val precio = obj.getDouble("precio")
                        val stock = obj.getInt("stock")

                        listaProductos.add(Triple(id, nombre, precio))
                        adapter.add("$nombre - $%.2f (Stock: $stock)".format(precio))
                    }
                    adapter.notifyDataSetChanged()
                } catch (e: Exception) {
                    Toast.makeText(this, "Error al cargar productos: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            },
            {
                Toast.makeText(this, "No se pudo conectar con el servidor", Toast.LENGTH_SHORT).show()
            })
        queue.add(request)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogLayout)
            .setPositiveButton("Agregar", null)
            .setNegativeButton("Cancelar", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val cantidadStr = etCantidad.text.toString().trim()
                val posicion = spinnerProducto.selectedItemPosition

                if (posicion < 0 || cantidadStr.isEmpty()) {
                    Toast.makeText(this, "Selecciona un producto e ingresa la cantidad", Toast.LENGTH_SHORT).show()
                } else {
                    val cantidad = cantidadStr.toIntOrNull()
                    if (cantidad == null || cantidad <= 0) {
                        Toast.makeText(this, "Ingresa una cantidad válida", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }

                    val (idProducto, nombreProducto, precio) = listaProductos[posicion]

                    // Verificar si el producto ya está en el carrito
                    val itemExistente = itemsCarrito.find { it.idProducto == idProducto }
                    if (itemExistente != null) {
                        itemExistente.cantidad += cantidad
                    } else {
                        itemsCarrito.add(ItemCarrito(idProducto, nombreProducto, precio, cantidad))
                    }

                    actualizarUI()
                    Toast.makeText(this, "✅ Producto agregado al carrito", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }

    private fun mostrarDialogEditarCantidad(item: ItemCarrito) {
        val dialogLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }

        val tvTitulo = TextView(this).apply {
            text = "✏️ Editar Cantidad"
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 20)
        }

        val tvProducto = TextView(this).apply {
            text = "Producto: ${item.nombreProducto}"
            textSize = 16f
            setPadding(0, 0, 0, 20)
        }

        val layoutCantidad = TextInputLayout(this).apply { hint = "Nueva Cantidad" }
        val etCantidad = TextInputEditText(this).apply {
            setText(item.cantidad.toString())
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        layoutCantidad.addView(etCantidad)

        dialogLayout.addView(tvTitulo)
        dialogLayout.addView(tvProducto)
        dialogLayout.addView(layoutCantidad)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogLayout)
            .setPositiveButton("Guardar", null)
            .setNegativeButton("Cancelar", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val cantidadStr = etCantidad.text.toString().trim()
                val nuevaCantidad = cantidadStr.toIntOrNull()

                if (nuevaCantidad == null || nuevaCantidad <= 0) {
                    Toast.makeText(this, "Ingresa una cantidad válida", Toast.LENGTH_SHORT).show()
                } else {
                    item.cantidad = nuevaCantidad
                    actualizarUI()
                    Toast.makeText(this, "✅ Cantidad actualizada", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }

    private fun confirmarFinalizarCompra() {
        if (itemsCarrito.isEmpty()) {
            Toast.makeText(this, "El carrito está vacío", Toast.LENGTH_SHORT).show()
            return
        }

        val total = calcularTotal()
        val mensaje = "¿Estás seguro de finalizar la compra?\n\nTotal a pagar: $%.2f".format(total)

        AlertDialog.Builder(this)
            .setTitle("Finalizar Compra")
            .setMessage(mensaje)
            .setPositiveButton("Confirmar") { _, _ ->
                finalizarCompra()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun finalizarCompra() {
        val idCliente = 1 // Por ahora usamos cliente 1, puedes cambiarlo o pedir el ID
        val total = calcularTotal()

        // Crear array JSON de productos
        val productosArray = JSONArray()
        itemsCarrito.forEach { item ->
            val productoJSON = JSONObject()
            productoJSON.put("id_producto", item.idProducto)
            productoJSON.put("cantidad", item.cantidad)
            productosArray.put(productoJSON)
        }

        // Convertir a string para enviarlo como parámetro GET
        val productosJson = productosArray.toString()

        // Construir URL con parámetros GET
        val url = "${baseUrl}venta/insertarVenta.php?id_cliente=$idCliente&total=$total&productos=$productosJson"

        val stringRequest = StringRequest(Request.Method.GET, url,
            { response ->
                try {
                    val jsonResponse = JSONObject(response)
                    if (jsonResponse.getBoolean("exito")) {
                        val idVenta = jsonResponse.getInt("id_venta")
                        Toast.makeText(this, "✅ ${jsonResponse.getString("mensaje")}\nVenta #$idVenta", Toast.LENGTH_LONG).show()
                        itemsCarrito.clear()
                        actualizarUI()
                    } else {
                        Toast.makeText(this, "❌ Error: ${jsonResponse.getString("mensaje")}", Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Error al procesar respuesta: ${e.message}", Toast.LENGTH_LONG).show()
                }
            },
            { error ->
                Toast.makeText(this, "Error de conexión: ${error.message}", Toast.LENGTH_LONG).show()
            })

        queue.add(stringRequest)
    }
}