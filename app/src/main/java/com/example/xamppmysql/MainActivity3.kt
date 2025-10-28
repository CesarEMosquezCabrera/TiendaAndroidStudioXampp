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
data class Categoria(
    val id: String,
    val nombreCategoria: String,
    val descCateg: String
)

class MainActivity3 : AppCompatActivity() {

    // Vistas CRUD
    private lateinit var layoutCrud: LinearLayout
    private lateinit var tvIpActual: TextView
    private lateinit var containerCategorias: LinearLayout
    private lateinit var scrollCategorias: ScrollView
    private lateinit var tvMensajeVacio: TextView
    private lateinit var fabAgregar: FloatingActionButton

    private val listaCategorias = mutableListOf<Categoria>()
    private lateinit var queue: RequestQueue

    private var baseUrl = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main3)

        inicializarVistas()
        configurarListeners()

        // Botón para volver al menú principal
        val btnIrVolver = findViewById<Button>(R.id.btnIrCliente)
        btnIrVolver.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

        // Recibir la IP enviada desde MainActivity
        val baseUrlRecibida = intent.getStringExtra("IP_SERVIDOR")
        if (baseUrlRecibida != null) {
            baseUrl = baseUrlRecibida
        }

        tvIpActual.text = "Conectado a: $baseUrl"

        queue = Volley.newRequestQueue(this)

        layoutCrud.visibility = View.VISIBLE
        cargarCategorias()
    }

    private fun inicializarVistas() {
        layoutCrud = findViewById(R.id.layoutCrud)
        tvIpActual = findViewById(R.id.tvIpActual)
        containerCategorias = findViewById(R.id.containerCategorias)
        scrollCategorias = findViewById(R.id.scrollCategorias)
        tvMensajeVacio = findViewById(R.id.tvMensajeVacio)
        fabAgregar = findViewById(R.id.fabAgregar)
    }

    private fun configurarListeners() {
        fabAgregar.setOnClickListener { mostrarDialogAgregar() }
    }

    private fun cargarCategorias() {
        val url = "${baseUrl}categoria/listarCategoriasjson.php"

        val stringRequest = StringRequest(Request.Method.GET, url,
            { response ->
                try {
                    val jsonArray = JSONArray(response)
                    listaCategorias.clear()

                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        val categoria = Categoria(
                            id = obj.getString("id"),
                            nombreCategoria = obj.getString("nombreCategoria"),
                            descCateg = obj.getString("descCateg")
                        )
                        listaCategorias.add(categoria)
                    }

                    actualizarUI()
                } catch (e: Exception) {
                    mostrarError("Error al procesar datos: ${e.message}")
                }
            },
            { mostrarError("Error al cargar categorías") })

        queue.add(stringRequest)
    }

    private fun actualizarUI() {
        containerCategorias.removeAllViews()

        if (listaCategorias.isEmpty()) {
            scrollCategorias.visibility = View.GONE
            tvMensajeVacio.visibility = View.VISIBLE
        } else {
            scrollCategorias.visibility = View.VISIBLE
            tvMensajeVacio.visibility = View.GONE
            listaCategorias.forEach { categoria ->
                containerCategorias.addView(crearItemCategoria(categoria))
            }
        }
    }

    private fun crearItemCategoria(categoria: Categoria): View {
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
            text = categoria.nombreCategoria
            textSize = 18f
            setTextColor(Color.BLACK)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val tvDescripcion = TextView(this).apply {
            text = "Descripción: ${categoria.descCateg}"
            textSize = 14f
            setTextColor(Color.parseColor("#666666"))
            setPadding(0, 8, 0, 0)
        }

        val tvId = TextView(this).apply {
            text = "ID: ${categoria.id}"
            textSize = 12f
            setTextColor(Color.parseColor("#999999"))
            setPadding(0, 8, 0, 0)
        }

        infoLayout.addView(tvNombre)
        infoLayout.addView(tvDescripcion)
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
            setOnClickListener { mostrarDialogEditar(categoria) }
        }

        val btnEliminar = Button(this).apply {
            text = "🗑️ Eliminar"
            textSize = 12f
            layoutParams = LinearLayout.LayoutParams(220, 100)
            setTextColor(Color.parseColor("#F44336"))
            setOnClickListener { confirmarEliminar(categoria) }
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
            text = "➕ Agregar Categoría"
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 40)
        }

        val layoutNombre = TextInputLayout(this).apply { hint = "Nombre de la Categoría" }
        val etNombre = TextInputEditText(this)
        layoutNombre.addView(etNombre)

        val layoutDescripcion = TextInputLayout(this).apply { hint = "Descripción" }
        val etDescripcion = TextInputEditText(this)
        layoutDescripcion.addView(etDescripcion)

        dialogLayout.addView(tvTitulo)
        dialogLayout.addView(layoutNombre)
        dialogLayout.addView(layoutDescripcion)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogLayout)
            .setPositiveButton("Guardar", null)
            .setNegativeButton("Cancelar", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val nombre = etNombre.text.toString().trim()
                val descripcion = etDescripcion.text.toString().trim()

                if (nombre.isEmpty() || descripcion.isEmpty()) {
                    Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                } else {
                    insertarCategoria(nombre, descripcion)
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }

    private fun mostrarDialogEditar(categoria: Categoria) {
        val dialogLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }

        val tvTitulo = TextView(this).apply {
            text = "✏️ Editar Categoría"
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val layoutNombre = TextInputLayout(this).apply { hint = "Nombre de la Categoría" }
        val etNombre = TextInputEditText(this).apply { setText(categoria.nombreCategoria) }
        layoutNombre.addView(etNombre)

        val layoutDescripcion = TextInputLayout(this).apply { hint = "Descripción" }
        val etDescripcion = TextInputEditText(this).apply { setText(categoria.descCateg) }
        layoutDescripcion.addView(etDescripcion)

        dialogLayout.addView(tvTitulo)
        dialogLayout.addView(layoutNombre)
        dialogLayout.addView(layoutDescripcion)

        val dialog = AlertDialog.Builder(this)
            .setView(dialogLayout)
            .setPositiveButton("Guardar", null)
            .setNegativeButton("Cancelar", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val nombre = etNombre.text.toString().trim()
                val descripcion = etDescripcion.text.toString().trim()

                if (nombre.isEmpty() || descripcion.isEmpty()) {
                    Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                } else {
                    actualizarCategoria(categoria.id, nombre, descripcion)
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }

    private fun confirmarEliminar(categoria: Categoria) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar Categoría")
            .setMessage("¿Estás seguro de eliminar '${categoria.nombreCategoria}'?")
            .setPositiveButton("Eliminar") { _, _ -> eliminarCategoria(categoria.id) }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun insertarCategoria(nombreCategoria: String, descCateg: String) {
        val url = "${baseUrl}categoria/insertarCategoria.php?nombreCategoria=$nombreCategoria&descCateg=$descCateg"
        val stringRequest = StringRequest(Request.Method.GET, url,
            { response ->
                try {
                    val jsonResponse = JSONObject(response)
                    Toast.makeText(this, jsonResponse.getString("mensaje"), Toast.LENGTH_SHORT).show()
                    cargarCategorias()
                } catch (e: Exception) {
                    mostrarError("Error al insertar: ${e.message}")
                }
            },
            { mostrarError("Error de conexión al insertar") })
        queue.add(stringRequest)
    }

    private fun actualizarCategoria(id: String, nombreCategoria: String, descCateg: String) {
        val url = "${baseUrl}categoria/actualizarCategoria.php?id=$id&nombreCategoria=$nombreCategoria&descCateg=$descCateg"
        val stringRequest = StringRequest(Request.Method.GET, url,
            { response ->
                try {
                    val jsonResponse = JSONObject(response)
                    Toast.makeText(this, jsonResponse.getString("mensaje"), Toast.LENGTH_SHORT).show()
                    cargarCategorias()
                } catch (e: Exception) {
                    mostrarError("Error al actualizar: ${e.message}")
                }
            },
            { mostrarError("Error de conexión al actualizar") })
        queue.add(stringRequest)
    }

    private fun eliminarCategoria(id: String) {
        val url = "${baseUrl}categoria/eliminarCategoria.php?id=$id"
        val stringRequest = StringRequest(Request.Method.GET, url,
            { response ->
                try {
                    val jsonResponse = JSONObject(response)
                    Toast.makeText(this, jsonResponse.getString("mensaje"), Toast.LENGTH_SHORT).show()
                    cargarCategorias()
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