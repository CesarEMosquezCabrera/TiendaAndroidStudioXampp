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
data class Cliente(
    val id: String,
    val nombre: String,
    val telefono: String
)

class MainActivity5 : AppCompatActivity() {

    // Vistas CRUD
    private lateinit var layoutCrud: LinearLayout
    private lateinit var tvIpActual: TextView
    private lateinit var containerClientes: LinearLayout
    private lateinit var scrollClientes: ScrollView
    private lateinit var tvMensajeVacio: TextView
    private lateinit var fabAgregar: FloatingActionButton

    private val listaClientes = mutableListOf<Cliente>()
    private lateinit var queue: RequestQueue

    private var baseUrl = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main5)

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
        cargarClientes()
    }

    private fun inicializarVistas() {
        layoutCrud = findViewById(R.id.layoutCrud)
        tvIpActual = findViewById(R.id.tvIpActual)
        containerClientes = findViewById(R.id.containerClientes)
        scrollClientes = findViewById(R.id.scrollClientes)
        tvMensajeVacio = findViewById(R.id.tvMensajeVacio)
        fabAgregar = findViewById(R.id.fabAgregar)
    }

    private fun configurarListeners() {
        fabAgregar.setOnClickListener { mostrarDialogAgregar() }
    }

    private fun cargarClientes() {
        val url = "${baseUrl}cliente/listarClientesjson.php"

        val stringRequest = StringRequest(Request.Method.GET, url,
            { response ->
                try {
                    val jsonArray = JSONArray(response)
                    listaClientes.clear()

                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)
                        val cliente = Cliente(
                            id = obj.getString("id"),
                            nombre = obj.getString("nombre"),
                            telefono = obj.getString("telefono")
                        )
                        listaClientes.add(cliente)
                    }

                    actualizarUI()
                } catch (e: Exception) {
                    mostrarError("Error al procesar datos: ${e.message}")
                }
            },
            { mostrarError("Error al cargar telefonos") })

        queue.add(stringRequest)
    }

    private fun actualizarUI() {
        containerClientes.removeAllViews()

        if (listaClientes.isEmpty()) {
            scrollClientes.visibility = View.GONE
            tvMensajeVacio.visibility = View.VISIBLE
        } else {
            scrollClientes.visibility = View.VISIBLE
            tvMensajeVacio.visibility = View.GONE
            listaClientes.forEach { cliente ->
                containerClientes.addView(crearItemCliente(cliente))
            }
        }
    }

    private fun crearItemCliente(cliente: Cliente): View {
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
            text = cliente.nombre
            textSize = 18f
            setTextColor(Color.BLACK)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val tvDescripcion = TextView(this).apply {
            text = "Descripción: ${cliente.telefono}"
            textSize = 14f
            setTextColor(Color.parseColor("#666666"))
            setPadding(0, 8, 0, 0)
        }

        val tvId = TextView(this).apply {
            text = "ID: ${cliente.id}"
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
            setOnClickListener { mostrarDialogEditar(cliente) }
        }

        val btnEliminar = Button(this).apply {
            text = "🗑️ Eliminar"
            textSize = 12f
            layoutParams = LinearLayout.LayoutParams(220, 100)
            setTextColor(Color.parseColor("#F44336"))
            setOnClickListener { confirmarEliminar(cliente) }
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
            text = "➕ Agregar Telefono"
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 40)
        }

        val layoutNombre = TextInputLayout(this).apply { hint = "Nombre del Cliente" }
        val etNombre = TextInputEditText(this)
        layoutNombre.addView(etNombre)

        val layoutDescripcion = TextInputLayout(this).apply { hint = "Numero de Telefono" }
        val etDescripcion = TextInputEditText(this).apply {
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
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
                val telefono = etDescripcion.text.toString().trim()

                if (nombre.isEmpty() || telefono.isEmpty()) {
                    Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                } else {
                    insertarCliente(nombre, telefono)
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }

    private fun mostrarDialogEditar(cliente: Cliente) {
        val dialogLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }

        val tvTitulo = TextView(this).apply {
            text = "✏️ Editar Telefono"
            textSize = 20f
            setTypeface(null, android.graphics.Typeface.BOLD)
        }

        val layoutNombre = TextInputLayout(this).apply { hint = "Nombre de la Telefono" }
        val etNombre = TextInputEditText(this).apply { setText(cliente.nombre) }
        layoutNombre.addView(etNombre)

        val layoutDescripcion = TextInputLayout(this).apply { hint = "Descripción" }
        val etDescripcion = TextInputEditText(this).apply { setText(cliente.telefono) }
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
                val telefono = etDescripcion.text.toString().trim()

                if (nombre.isEmpty() || telefono.isEmpty()) {
                    Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                } else {
                    actualizarCliente(cliente.id, nombre, telefono)
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }

    private fun confirmarEliminar(cliente: Cliente) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar Telefono")
            .setMessage("¿Estás seguro de eliminar '${cliente.nombre}'?")
            .setPositiveButton("Eliminar") { _, _ -> eliminarCliente(cliente.id) }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun insertarCliente(nombre: String, telefono: String) {
        val url = "${baseUrl}cliente/insertarCliente.php?nombre=$nombre&telefono=$telefono"
        val stringRequest = StringRequest(Request.Method.GET, url,
            { response ->
                try {
                    val jsonResponse = JSONObject(response)
                    Toast.makeText(this, jsonResponse.getString("mensaje"), Toast.LENGTH_SHORT).show()
                    cargarClientes()
                } catch (e: Exception) {
                    mostrarError("Error al insertar: ${e.message}")
                }
            },
            { mostrarError("Error de conexión al insertar") })
        queue.add(stringRequest)
    }

    private fun actualizarCliente(id: String, nombre: String, telefono: String) {
        val url = "${baseUrl}cliente/actualizarCliente.php?id=$id&nombre=$nombre&telefono=$telefono"
        val stringRequest = StringRequest(Request.Method.GET, url,
            { response ->
                try {
                    val jsonResponse = JSONObject(response)
                    Toast.makeText(this, jsonResponse.getString("mensaje"), Toast.LENGTH_SHORT).show()
                    cargarClientes()
                } catch (e: Exception) {
                    mostrarError("Error al actualizar: ${e.message}")
                }
            },
            { mostrarError("Error de conexión al actualizar") })
        queue.add(stringRequest)
    }

    private fun eliminarCliente(id: String) {
        val url = "${baseUrl}cliente/eliminarCliente.php?id=$id"
        val stringRequest = StringRequest(Request.Method.GET, url,
            { response ->
                try {
                    val jsonResponse = JSONObject(response)
                    Toast.makeText(this, jsonResponse.getString("mensaje"), Toast.LENGTH_SHORT).show()
                    cargarClientes()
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