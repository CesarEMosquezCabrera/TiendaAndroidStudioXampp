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

// Modelo de datos
data class Producto(
    val id: String,
    val nombre: String,
    val precio: String,
    val stock: String,
    val categoria: String
)

class MainActivity2 : AppCompatActivity() {

    // Vistas CRUD
    private lateinit var layoutCrud: LinearLayout
    private lateinit var tvIpActual: TextView
    private lateinit var containerProductos: LinearLayout
    private lateinit var scrollProductos: ScrollView
    private lateinit var tvMensajeVacio: TextView
    private lateinit var fabAgregar: FloatingActionButton

    private val listaProductos = mutableListOf<Producto>()
    private lateinit var queue: RequestQueue

    // 🔧 URL base modificable
    private var baseUrl = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main2)

        // Inicializar vistas
        inicializarVistas()
        configurarListeners()

        // Botón para volver al menú principal
        val btnIrVolver = findViewById<Button>(R.id.btnIrCliente)
        btnIrVolver.setOnClickListener {
            //No funciona
            //layoutConfigIP.visibility = View.GONE
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

        // ✅ Recibir la IP enviada desde MainActivity
        val baseUrlRecibida = intent.getStringExtra("IP_SERVIDOR")
        if (baseUrlRecibida != null) {
            baseUrl = baseUrlRecibida
        }

        // Mostrar IP actual en pantalla
        tvIpActual.text = "Conectado a: $baseUrl"

        // Inicializar cola de peticiones
        queue = Volley.newRequestQueue(this)

        // Cargar productos automáticamente
        layoutCrud.visibility = View.VISIBLE
        cargarProductos()
    }

    private fun inicializarVistas() {
        layoutCrud = findViewById(R.id.layoutCrud)
        tvIpActual = findViewById(R.id.tvIpActual)
        containerProductos = findViewById(R.id.containerProductos)
        scrollProductos = findViewById(R.id.scrollProductos)
        tvMensajeVacio = findViewById(R.id.tvMensajeVacio)
        fabAgregar = findViewById(R.id.fabAgregar)
    }

    private fun configurarListeners() {
        fabAgregar.setOnClickListener { mostrarDialogAgregar() }
    }

    private fun cargarProductos() {
        val url = "${baseUrl}/producto/listarproductosjson.php"

        val stringRequest = StringRequest(Request.Method.GET, url,
            { response ->
                try {
                    val jsonArray = JSONArray(response)
                    listaProductos.clear()

                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        val producto = Producto(
                            id = obj.getString("id"),
                            nombre = obj.getString("nombre"),
                            precio = obj.getString("precio"),
                            stock = obj.getString("stock"),
                            categoria = obj.getString("categoria")
                        )
                        listaProductos.add(producto)
                    }

                    actualizarUI()
                } catch (e: Exception) {
                    mostrarError("Error al procesar datos: ${e.message}")
                }
            },
            { mostrarError("Error al cargar productos") })

        queue.add(stringRequest)
    }

    private fun actualizarUI() {
        containerProductos.removeAllViews()

        if (listaProductos.isEmpty()) {
            scrollProductos.visibility = View.GONE
            tvMensajeVacio.visibility = View.VISIBLE
        } else {
            scrollProductos.visibility = View.VISIBLE
            tvMensajeVacio.visibility = View.GONE
            listaProductos.forEach { producto ->
                containerProductos.addView(crearItemProducto(producto))
            }
        }
    }

    private fun crearItemProducto(producto: Producto): View {
        val colorFondo = when {
            producto.stock.toInt() > 20 -> Color.parseColor("#E8F5E9") // verde claro
            producto.stock.toInt() in 10..20 -> Color.parseColor("#FFF8E1") // amarillo claro
            else -> Color.parseColor("#FFEBEE") // rojo claro
        }

        val cardView = CardView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { setMargins(16, 8, 16, 8) }
            radius = 16f
            cardElevation = 4f
            setCardBackgroundColor(colorFondo)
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
            text = producto.nombre
            textSize = 18f
            setTextColor(Color.BLACK)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val tvPrecio = TextView(this).apply {
            text = "Precio: $${producto.precio}"
            textSize = 14f
            setTextColor(Color.parseColor("#4CAF50"))
            setPadding(0, 8, 0, 0)
        }

        val tvStock = TextView(this).apply {
            text = "Stock: ${producto.stock} unidades"
            textSize = 14f
            setTextColor(Color.parseColor("#666666"))
            setPadding(0, 4, 0, 0)
        }

        val tvCategoria = TextView(this).apply {
            text = "Categoria: ${producto.categoria} "
            textSize = 14f
            setTextColor(Color.parseColor("#666666"))
            setPadding(0, 4, 0, 0)
        }

        val tvId = TextView(this).apply {
            text = "ID: ${producto.id}"
            textSize = 12f
            setTextColor(Color.parseColor("#999999"))
            setPadding(0, 8, 0, 0)
        }

        infoLayout.addView(tvNombre)
        infoLayout.addView(tvPrecio)
        infoLayout.addView(tvStock)
        infoLayout.addView(tvCategoria)
        infoLayout.addView(tvId)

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
            setOnClickListener { mostrarDialogEditar(producto) }
        }

        val btnEliminar = Button(this).apply {
            text = "🗑️ Eliminar"
            textSize = 12f
            layoutParams = LinearLayout.LayoutParams(220, 100)
            setTextColor(Color.parseColor("#F44336"))
            setOnClickListener { confirmarEliminar(producto) }
        }

        botonesLayout.addView(btnEditar)
        botonesLayout.addView(btnEliminar)

        mainLayout.addView(infoLayout)
        mainLayout.addView(botonesLayout)
        cardView.addView(mainLayout)

        return cardView
    }

    private fun mostrarDialogAgregar() {
        val dialogLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }

        val tvTitulo = TextView(this).apply {
            text = "➕ Agregar Producto"
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 40)
        }

        val layoutNombre = TextInputLayout(this).apply { hint = "Nombre del Producto" }
        val etNombre = TextInputEditText(this)
        layoutNombre.addView(etNombre)

        val layoutPrecio = TextInputLayout(this).apply { hint = "Precio" }
        val etPrecio = TextInputEditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        layoutPrecio.addView(etPrecio)

        val layoutStock = TextInputLayout(this).apply { hint = "Stock" }
        val etStock = TextInputEditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        layoutStock.addView(etStock)

        //para las categorias
        val tvCategoria = TextView(this).apply {
            text = "Categoría:"
            setPadding(0, 30, 0, 10)
        }
        val spinnerCategoria = Spinner(this)

        val categorias = mutableListOf<Pair<Int, String>>() // ID y nombre
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, mutableListOf<String>())
        spinnerCategoria.adapter = adapter

        val url = "${baseUrl}/categoria/listarCategoriasjson.php"
        val request = StringRequest(Request.Method.GET, url,
            { response ->
                try {
                    val jsonArray = JSONArray(response)
                    adapter.clear()
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        val id = obj.getInt("id")
                        val nombre = obj.getString("nombreCategoria")
                        categorias.add(Pair(id, nombre))
                        adapter.add(nombre)
                    }
                    adapter.notifyDataSetChanged()
                } catch (e: Exception) {
                    Toast.makeText(this, "Error al cargar categorías", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Toast.makeText(this, "No se pudo conectar con el servidor", Toast.LENGTH_SHORT).show()
            })
        Volley.newRequestQueue(this).add(request)

        //fin categorias

        dialogLayout.addView(tvTitulo)
        dialogLayout.addView(layoutNombre)
        dialogLayout.addView(layoutPrecio)
        dialogLayout.addView(layoutStock)
        dialogLayout.addView(tvCategoria)
        dialogLayout.addView(spinnerCategoria)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogLayout)
            .setPositiveButton("Guardar", null)
            .setNegativeButton("Cancelar", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val nombre = etNombre.text.toString().trim()
                val precio = etPrecio.text.toString().trim()
                val stock = etStock.text.toString().trim()
                val posicion = spinnerCategoria.selectedItemPosition

                if (nombre.isEmpty() || precio.isEmpty() || stock.isEmpty() || posicion < 0) {
                    Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                } else {
                    val idCategoria = categorias[posicion].first
                    insertarProducto(nombre, precio, stock, idCategoria)
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }

    private fun mostrarDialogEditar(producto: Producto) {
        val dialogLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }

        val tvTitulo = TextView(this).apply {
            text = "✏️ Editar Producto"
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val layoutNombre = TextInputLayout(this).apply { hint = "Nombre del Producto" }
        val etNombre = TextInputEditText(this).apply { setText(producto.nombre) }
        layoutNombre.addView(etNombre)

        val layoutPrecio = TextInputLayout(this).apply { hint = "Precio" }
        val etPrecio = TextInputEditText(this).apply {
            setText(producto.precio)
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        layoutPrecio.addView(etPrecio)

        val layoutStock = TextInputLayout(this).apply { hint = "Stock" }
        val etStock = TextInputEditText(this).apply {
            setText(producto.stock)
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        layoutStock.addView(etStock)

        //para las categorias
        val tvCategoria = TextView(this).apply {
            text = "Categoría:"
            setPadding(0, 30, 0, 10)
        }
        val spinnerCategoria = Spinner(this)

        val categorias = mutableListOf<Pair<Int, String>>() // ID y nombre
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, mutableListOf<String>())
        spinnerCategoria.adapter = adapter

        val url = "${baseUrl}/categoria/listarCategoriasjson.php"
        val request = StringRequest(Request.Method.GET, url,
            { response ->
                try {
                    val jsonArray = JSONArray(response)
                    adapter.clear()
                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        val id = obj.getInt("id")
                        val nombre = obj.getString("nombreCategoria")
                        categorias.add(Pair(id, nombre))
                        adapter.add(nombre)
                    }
                    adapter.notifyDataSetChanged()
                } catch (e: Exception) {
                    Toast.makeText(this, "Error al cargar categorías", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Toast.makeText(this, "No se pudo conectar con el servidor", Toast.LENGTH_SHORT).show()
            })
        Volley.newRequestQueue(this).add(request)

        //fin categorias

        dialogLayout.addView(tvTitulo)
        dialogLayout.addView(layoutNombre)
        dialogLayout.addView(layoutPrecio)
        dialogLayout.addView(layoutStock)
        dialogLayout.addView(tvCategoria)
        dialogLayout.addView(spinnerCategoria)


        val dialog = AlertDialog.Builder(this)
            .setView(dialogLayout)
            .setPositiveButton("Guardar", null)
            .setNegativeButton("Cancelar", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val nombre = etNombre.text.toString().trim()
                val precio = etPrecio.text.toString().trim()
                val stock = etStock.text.toString().trim()
                val posicion = spinnerCategoria.selectedItemPosition

                if (nombre.isEmpty() || precio.isEmpty() || stock.isEmpty() || posicion < 0) {
                    Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                } else {
                    val idCategoria = categorias[posicion].first
                    actualizarProducto(producto.id, nombre, precio, stock,idCategoria)
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }

    private fun confirmarEliminar(producto: Producto) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar Producto")
            .setMessage("¿Estás seguro de eliminar '${producto.nombre}'?")
            .setPositiveButton("Eliminar") { _, _ -> eliminarProducto(producto.id) }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun insertarProducto(nombre: String, precio: String, stock: String, idCategoria: Int) {
        val url = "${baseUrl}/producto/insertarproducto.php?nombre=$nombre&precio=$precio&stock=$stock&idCategoria=$idCategoria"
        val stringRequest = StringRequest(Request.Method.GET, url,
            { response ->
                try {
                    val jsonResponse = JSONObject(response)
                    Toast.makeText(this, jsonResponse.getString("mensaje"), Toast.LENGTH_SHORT).show()
                    cargarProductos()
                } catch (e: Exception) {
                    mostrarError("Error al insertar: ${e.message}")
                }
            },
            { mostrarError("Error de conexión al insertar") })
        queue.add(stringRequest)
    }

    private fun actualizarProducto(id: String, nombre: String, precio: String, stock: String ,idCategoria:Int) {
        val url = "${baseUrl}/producto/actualizarproducto.php?id=$id&nombre=$nombre&precio=$precio&stock=$stock&idCategoria=$idCategoria"
        val stringRequest = StringRequest(Request.Method.GET, url,
            { response ->
                try {
                    val jsonResponse = JSONObject(response)
                    Toast.makeText(this, jsonResponse.getString("mensaje"), Toast.LENGTH_SHORT).show()
                    cargarProductos()
                } catch (e: Exception) {
                    mostrarError("Error al actualizar: ${e.message}")
                }
            },
            { mostrarError("Error de conexión al actualizar") })
        queue.add(stringRequest)
    }

    private fun eliminarProducto(id: String) {
        val url = "${baseUrl}/producto/eliminarproducto.php?id=$id"
        val stringRequest = StringRequest(Request.Method.GET, url,
            { response ->
                try {
                    val jsonResponse = JSONObject(response)
                    Toast.makeText(this, jsonResponse.getString("mensaje"), Toast.LENGTH_SHORT).show()
                    cargarProductos()
                } catch (e: Exception) {
                    mostrarError("Error al eliminar: ${e.message}")
                }
            },
            { mostrarError("Error de conexión al eliminar") })
        queue.add(stringRequest)
    }

    private fun mostrarError(error: String) {
        Toast.makeText(this, error, Toast.LENGTH_LONG).show()
    }
}
