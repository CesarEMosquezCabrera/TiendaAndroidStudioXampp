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
import org.json.JSONArray
import org.json.JSONObject
import android.content.Intent

// Modelos de datos
data class ProductoDetalle(
    val idProducto: Int,
    val nombre: String,
    val precio: Double,
    val cantidad: Int
) {
    fun subtotal(): Double = precio * cantidad
}

data class Cliente2(
    val idCliente: Int,
    val nombre: String,
    val telefono: String
)

data class Venta(
    val idVenta: Int,
    val total: Double,
    val fecha: String,
    val cliente: Cliente2,
    val productos: MutableList<ProductoDetalle> = mutableListOf()
)

class MainActivity4 : AppCompatActivity() {

    private lateinit var layoutCrud: LinearLayout
    private lateinit var tvIpActual: TextView
    private lateinit var containerVentas: LinearLayout
    private lateinit var scrollVentas: ScrollView
    private lateinit var tvMensajeVacio: TextView
    private lateinit var fabAgregar: FloatingActionButton

    private val listaVentas = mutableListOf<Venta>()
    private lateinit var queue: RequestQueue
    private var baseUrl = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main4)

        inicializarVistas()
        configurarListeners()

        val baseUrlRecibida = intent.getStringExtra("IP_SERVIDOR")
        if (baseUrlRecibida != null) {
            baseUrl = baseUrlRecibida
        }

        tvIpActual.text = "Conectado a: $baseUrl"
        queue = Volley.newRequestQueue(this)

        layoutCrud.visibility = View.VISIBLE
        cargarVentas()
    }

    private fun inicializarVistas() {
        layoutCrud = findViewById(R.id.layoutCrud)
        tvIpActual = findViewById(R.id.tvIpActual)
        containerVentas = findViewById(R.id.containerVentas)
        scrollVentas = findViewById(R.id.scrollVentas)
        tvMensajeVacio = findViewById(R.id.tvMensajeVacio)
        fabAgregar = findViewById(R.id.fabAgregar)
    }

    private fun configurarListeners() {
        fabAgregar.setOnClickListener {
            val intent = Intent(this, MainActivity6::class.java)
            intent.putExtra("IP_SERVIDOR", baseUrl)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnIrVenta).setOnClickListener {
            finish()
        }
    }

    private fun cargarVentas() {
        val url = "${baseUrl}venta/listarVentasjson.php"

        val stringRequest = StringRequest(Request.Method.GET, url,
            { response ->
                try {
                    val jsonArray = JSONArray(response)
                    listaVentas.clear()

                    // Mapa para agrupar ventas
                    val ventasMap = mutableMapOf<Int, Venta>()

                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)

                        val idVenta = obj.getInt("id_venta")

                        // Si la venta no existe en el mapa, crearla
                        if (!ventasMap.containsKey(idVenta)) {
                            val clienteObj = obj.getJSONObject("cliente")
                            val cliente = Cliente2(
                                idCliente = clienteObj.getInt("id_cliente"),
                                nombre = clienteObj.getString("nombre"),
                                telefono = clienteObj.getString("telefono")
                            )

                            ventasMap[idVenta] = Venta(
                                idVenta = idVenta,
                                total = obj.getDouble("total"),
                                fecha = obj.getString("fecha_creacion"),
                                cliente = cliente
                            )
                        }

                        // Agregar producto al detalle de la venta
                        val detalleObj = obj.getJSONObject("detalle")
                        val productoObj = detalleObj.getJSONObject("producto")

                        val producto = ProductoDetalle(
                            idProducto = productoObj.getInt("id_producto"),
                            nombre = productoObj.getString("nombre"),
                            precio = productoObj.getDouble("precio"),
                            cantidad = detalleObj.getInt("cantidad")
                        )

                        ventasMap[idVenta]?.productos?.add(producto)
                    }

                    listaVentas.addAll(ventasMap.values)
                    actualizarUI()
                } catch (e: Exception) {
                    mostrarError("Error al procesar datos: ${e.message}")
                }
            },
            { mostrarError("Error al cargar ventas") })

        queue.add(stringRequest)
    }

    private fun actualizarUI() {
        containerVentas.removeAllViews()

        if (listaVentas.isEmpty()) {
            scrollVentas.visibility = View.GONE
            tvMensajeVacio.visibility = View.VISIBLE
        } else {
            scrollVentas.visibility = View.VISIBLE
            tvMensajeVacio.visibility = View.GONE
            listaVentas.forEach { venta ->
                containerVentas.addView(crearItemVenta(venta))
            }
        }
    }

    private fun crearItemVenta(venta: Venta): View {
        val cardView = CardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(16, 8, 16, 8) }
            radius = 16f
            cardElevation = 4f
            setCardBackgroundColor(Color.WHITE)
            setOnClickListener { mostrarDetalleVenta(venta) }
        }

        val mainLayout = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        // Encabezado de la venta
        val headerLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val infoLayout = LinearLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            orientation = LinearLayout.VERTICAL
        }

        val tvVentaId = TextView(this).apply {
            text = "Venta #${venta.idVenta}"
            textSize = 20f
            setTextColor(Color.BLACK)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val tvCliente = TextView(this).apply {
            text = "Cliente2: ${venta.cliente.nombre}"
            textSize = 16f
            setTextColor(Color.parseColor("#333333"))
            setPadding(0, 8, 0, 0)
        }

        val tvTelefono = TextView(this).apply {
            text = "📞 ${venta.cliente.telefono}"
            textSize = 14f
            setTextColor(Color.parseColor("#666666"))
            setPadding(0, 4, 0, 0)
        }

        val tvFecha = TextView(this).apply {
            text = "📅 ${venta.fecha}"
            textSize = 14f
            setTextColor(Color.parseColor("#666666"))
            setPadding(0, 4, 0, 0)
        }

        val tvProductos = TextView(this).apply {
            text = "📦 ${venta.productos.size} producto(s)"
            textSize = 14f
            setTextColor(Color.parseColor("#666666"))
            setPadding(0, 4, 0, 0)
        }

        infoLayout.addView(tvVentaId)
        infoLayout.addView(tvCliente)
        infoLayout.addView(tvTelefono)
        infoLayout.addView(tvFecha)
        infoLayout.addView(tvProductos)

        // Total en grande
        val tvTotal = TextView(this).apply {
            text = String.format("$%.2f", venta.total)
            textSize = 24f
            setTextColor(Color.parseColor("#4CAF50"))
            setTypeface(null, android.graphics.Typeface.BOLD)
            gravity = Gravity.END
        }

        headerLayout.addView(infoLayout)
        headerLayout.addView(tvTotal)

        // Indicador de que es clickeable
        val tvClickHint = TextView(this).apply {
            text = "👆 Toca para ver detalles"
            textSize = 12f
            setTextColor(Color.parseColor("#999999"))
            setPadding(0, 16, 0, 0)
            gravity = Gravity.CENTER
        }

        mainLayout.addView(headerLayout)
        mainLayout.addView(tvClickHint)
        cardView.addView(mainLayout)

        return cardView
    }

    private fun mostrarDetalleVenta(venta: Venta) {
        val dialogLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }

        // Título
        val tvTitulo = TextView(this).apply {
            text = "🧾 Detalle de Venta #${venta.idVenta}"
            textSize = 22f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 30)
            gravity = Gravity.CENTER
        }

        // Info del cliente
        val tvInfoCliente = TextView(this).apply {
            text = "👤 Cliente2: ${venta.cliente.nombre}\n📞 Teléfono: ${venta.cliente.telefono}\n📅 Fecha: ${venta.fecha}"
            textSize = 14f
            setTextColor(Color.parseColor("#333333"))
            setPadding(0, 0, 0, 20)
        }

        // Separador
        val separador1 = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                2
            )
            setBackgroundColor(Color.parseColor("#CCCCCC"))
        }

        // Título de productos
        val tvProductosTitulo = TextView(this).apply {
            text = "📦 Productos Comprados:"
            textSize = 16f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 20, 0, 10)
        }

        dialogLayout.addView(tvTitulo)
        dialogLayout.addView(tvInfoCliente)
        dialogLayout.addView(separador1)
        dialogLayout.addView(tvProductosTitulo)

        // Lista de productos
        venta.productos.forEach { producto ->
            val productoCard = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(16, 12, 16, 12)
                setBackgroundColor(Color.parseColor("#F5F5F5"))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 8, 0, 8)
                }
            }

            val tvProductoNombre = TextView(this).apply {
                text = producto.nombre
                textSize = 15f
                setTypeface(null, android.graphics.Typeface.BOLD)
                setTextColor(Color.BLACK)
            }

            val tvProductoDetalle = TextView(this).apply {
                text = "Precio: $%.2f × %d unidades".format(producto.precio, producto.cantidad)
                textSize = 13f
                setTextColor(Color.parseColor("#666666"))
                setPadding(0, 4, 0, 0)
            }

            val tvProductoSubtotal = TextView(this).apply {
                text = "Subtotal: $%.2f".format(producto.subtotal())
                textSize = 14f
                setTextColor(Color.parseColor("#4CAF50"))
                setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(0, 4, 0, 0)
            }

            productoCard.addView(tvProductoNombre)
            productoCard.addView(tvProductoDetalle)
            productoCard.addView(tvProductoSubtotal)
            dialogLayout.addView(productoCard)
        }

        // Separador
        val separador2 = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                2
            ).apply {
                setMargins(0, 20, 0, 20)
            }
            setBackgroundColor(Color.parseColor("#CCCCCC"))
        }

        // Total
        val tvTotalFinal = TextView(this).apply {
            text = "TOTAL: $%.2f".format(venta.total)
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setTextColor(Color.parseColor("#4CAF50"))
            gravity = Gravity.END
        }

        dialogLayout.addView(separador2)
        dialogLayout.addView(tvTotalFinal)

        // Scroll para el contenido
        val scrollView = ScrollView(this).apply {
            addView(dialogLayout)
        }

        AlertDialog.Builder(this)
            .setView(scrollView)
            .setPositiveButton("Cerrar", null)
            .create()
            .show()
    }

    private fun mostrarError(error: String) {
        Toast.makeText(this, error, Toast.LENGTH_LONG).show()
    }
}