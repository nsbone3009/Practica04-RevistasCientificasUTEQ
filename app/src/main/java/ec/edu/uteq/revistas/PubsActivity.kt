package ec.edu.uteq.revistas

import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import ec.edu.uteq.revistas.adapters.PublicacionAdapter
import ec.edu.uteq.revistas.api.Api
import ec.edu.uteq.revistas.models.Publicacion

class PubsActivity : AppCompatActivity() {
    private val datosOriginales = mutableListOf<Publicacion>()
    private val datosFiltrados = mutableListOf<Publicacion>()
    private val adaptador = PublicacionAdapter(datosFiltrados)
    private lateinit var id: String

    private lateinit var vistaCarga: View
    private lateinit var vistaError: View
    private lateinit var vistaVacio: View
    private lateinit var textoEstado: TextView
    private lateinit var hdrArticleCount: TextView
    private lateinit var inputBuscar: EditText
    private lateinit var btnLimpiarTexto: ImageView

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        id = intent.getStringExtra("issue_id").orEmpty()
        if (id.isBlank()) {
            finish()
            return
        }

        setContentView(R.layout.activity_pubs)
        aplicarWindowInsets(findViewById(R.id.raiz))

        findViewById<ImageView>(R.id.btn_regresar).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        val issueTitle = intent.getStringExtra("titulo").orEmpty()
        val volumen = intent.getStringExtra("volumen").orEmpty()
        val numero = intent.getStringExtra("numero").orEmpty()
        val anio = intent.getStringExtra("anio").orEmpty()

        val tituloHeader = if (issueTitle.isNotBlank()) {
            if (anio.isNotBlank() && !issueTitle.contains(anio)) "$issueTitle · $anio" else issueTitle
        } else if (volumen.isNotBlank()) {
            "Vol. $volumen · Núm. $numero · $anio"
        } else {
            "Edición seleccionada"
        }

        findViewById<TextView>(R.id.hdr_issue_title).text = tituloHeader
        hdrArticleCount = findViewById(R.id.hdr_article_count)

        vistaCarga = findViewById(R.id.layout_carga)
        vistaError = findViewById(R.id.layout_error)
        vistaVacio = findViewById(R.id.layout_vacio)
        textoEstado = findViewById(R.id.estado)
        inputBuscar = findViewById(R.id.input_buscar)
        btnLimpiarTexto = findViewById(R.id.btn_limpiar_texto)

        val recycler = findViewById<RecyclerView>(R.id.lista)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adaptador

        findViewById<MaterialButton>(R.id.btn_reintentar).setOnClickListener { cargar() }
        findViewById<MaterialButton>(R.id.btn_limpiar_busqueda).setOnClickListener {
            inputBuscar.setText("")
        }

        btnLimpiarTexto.setOnClickListener {
            inputBuscar.setText("")
        }

        inputBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                btnLimpiarTexto.visibility = if (s.isNullOrEmpty()) View.GONE else View.VISIBLE
                filtrar(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        cargar()
    }

    private fun cargar() {
        mostrarEstadoCarga()
        Api.cancelar(this, this)
        Api.get(this, this, "pubs.php?i_id=${Uri.encode(id)}", { arr ->
            datosOriginales.clear()
            for (i in 0 until arr.length()) {
                arr.optJSONObject(i)?.let { datosOriginales.add(Publicacion.desde(it)) }
            }
            filtrar(inputBuscar.text.toString())
        }, { errorMsg ->
            mostrarEstadoError(errorMsg)
        })
    }

    private fun filtrar(query: String) {
        datosFiltrados.clear()
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            datosFiltrados.addAll(datosOriginales)
        } else {
            for (item in datosOriginales) {
                if (item.titulo.lowercase().contains(q) || item.autores.lowercase().contains(q) || item.seccion.lowercase().contains(q)) {
                    datosFiltrados.add(item)
                }
            }
        }
        adaptador.notifyDataSetChanged()
        actualizarVistas()
    }

    private fun actualizarVistas() {
        if (datosOriginales.isEmpty()) {
            hdrArticleCount.text = "0 artículos"
            mostrarEstadoVacio("No hay artículos disponibles para esta edición.")
        } else if (datosFiltrados.isEmpty()) {
            hdrArticleCount.text = "${datosOriginales.size} artículos"
            mostrarEstadoVacio("No se encontraron artículos que coincidan con la búsqueda.")
        } else {
            mostrarEstadoExito()
            val totalText = "${datosOriginales.size} artículos disponibles"
            hdrArticleCount.text = totalText
            textoEstado.text = if (datosFiltrados.size == datosOriginales.size) {
                totalText
            } else {
                "${datosFiltrados.size} de ${datosOriginales.size} artículos"
            }
        }
    }

    private fun mostrarEstadoCarga() {
        vistaCarga.visibility = View.VISIBLE
        vistaError.visibility = View.GONE
        vistaVacio.visibility = View.GONE
    }

    private fun mostrarEstadoError(msg: String) {
        vistaCarga.visibility = View.GONE
        vistaError.visibility = View.VISIBLE
        vistaVacio.visibility = View.GONE
        findViewById<TextView>(R.id.texto_error)?.text = msg
    }

    private fun mostrarEstadoVacio(msg: String) {
        vistaCarga.visibility = View.GONE
        vistaError.visibility = View.GONE
        vistaVacio.visibility = View.VISIBLE
        findViewById<TextView>(R.id.texto_vacio)?.text = msg
    }

    private fun mostrarEstadoExito() {
        vistaCarga.visibility = View.GONE
        vistaError.visibility = View.GONE
        vistaVacio.visibility = View.GONE
    }

    override fun onDestroy() {
        Api.cancelar(this, this)
        super.onDestroy()
    }
}
