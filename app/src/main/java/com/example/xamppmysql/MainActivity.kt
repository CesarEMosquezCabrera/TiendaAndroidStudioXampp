package com.example.xamppmysql

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray
import android.content.Intent

class MainActivity : AppCompatActivity() {

    // Vistas de configuración IP
    private lateinit var layoutConfigIP: LinearLayout
    private lateinit var etConfigIP: EditText
    private lateinit var btnConectar: Button

    // Vistas menú principal
    private lateinit var layoutCrud: LinearLayout
    private lateinit var tvIpActual: TextView

    private lateinit var queue: RequestQueue
    private var baseUrl = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        inicializarVistas()
        configurarListeners()

        queue = Volley.newRequestQueue(this)
        mostrarConfiguracion()
    }

    private fun inicializarVistas() {
        // Configuración
        layoutConfigIP = findViewById(R.id.layoutConfigIP)
        etConfigIP = findViewById(R.id.etConfigIP)
        btnConectar = findViewById(R.id.btnConectar)

        // Menú principal
        layoutCrud = findViewById(R.id.layoutCrud)
        tvIpActual = findViewById(R.id.tvIpActual)
    }

    private fun configurarListeners() {
        btnConectar.setOnClickListener { conectarServidor() }
        findViewById<Button>(R.id.btnCambiarIP).setOnClickListener { mostrarConfiguracion() }

        // Botones de navegación
        findViewById<Button>(R.id.btnIrproducto).setOnClickListener {
            val intent = Intent(this, MainActivity2::class.java)
            intent.putExtra("IP_SERVIDOR", baseUrl)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnIrCategoria).setOnClickListener {
            val intent = Intent(this, MainActivity3::class.java)
            intent.putExtra("IP_SERVIDOR", baseUrl)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnIrVenta).setOnClickListener {
            val intent = Intent(this, MainActivity4::class.java)
            intent.putExtra("IP_SERVIDOR", baseUrl)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnIrCliente).setOnClickListener {
            val intent = Intent(this, MainActivity5::class.java)
            intent.putExtra("IP_SERVIDOR", baseUrl)
            startActivity(intent)
        }
    }

    private fun mostrarConfiguracion() {
        layoutConfigIP.visibility = View.VISIBLE
        layoutCrud.visibility = View.GONE
    }

    private fun conectarServidor() {
        val ip = etConfigIP.text.toString().trim()

        if (ip.isEmpty()) {
            Toast.makeText(this, "Por favor ingresa una IP", Toast.LENGTH_SHORT).show()
            return
        }

        if (!ip.matches(Regex("^\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}$")) && ip != "10.0.2.2") {
            Toast.makeText(this, "Formato de IP inválido", Toast.LENGTH_SHORT).show()
            return
        }

        baseUrl = "http://$ip/prueba1/"

        val url = "${baseUrl}/producto/listarproductosjson.php"

        val stringRequest = StringRequest(Request.Method.GET, url,
            { response ->
                try {
                    JSONArray(response)
                    tvIpActual.text = "Conectado a: $ip"
                    layoutConfigIP.visibility = View.GONE
                    layoutCrud.visibility = View.VISIBLE
                    Toast.makeText(this, "✅ Conexión exitosa!", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    mostrarError("Respuesta inválida del servidor")
                }
            },
            { error ->
                mostrarError("No se pudo conectar. Verifica que XAMPP esté corriendo y la IP sea correcta")
            })

        queue.add(stringRequest)
    }

    private fun mostrarError(error: String) {
        Toast.makeText(this, error, Toast.LENGTH_LONG).show()
    }
}