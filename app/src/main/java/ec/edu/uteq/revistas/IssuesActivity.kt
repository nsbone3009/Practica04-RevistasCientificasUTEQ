package ec.edu.uteq.revistas

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import ec.edu.uteq.revistas.adapters.IssueAdapter
import ec.edu.uteq.revistas.api.Api
import ec.edu.uteq.revistas.models.Issue

class IssuesActivity : AppCompatActivity() {
    private val datosOriginales = mutableListOf<Issue>()
    private val datosFiltrados = mutableListOf<Issue>()
    private val adaptador = IssueAdapter(datosFiltrados)
    private lateinit var id: String

    private lateinit var vistaCarga: View
    private lateinit var vistaError: View
    private lateinit var vistaVacio: View
    private lateinit var textoEstado: TextView
    private lateinit var spinnerAnio: Spinner

    private var anioSeleccionado: String = "Todos los años"

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        id = intent.getStringExtra("journal_id").orEmpty()
        if (id.isBlank()) {
            finish()
            return
        }

        setContentView(R.layout.activity_issues)
        aplicarWindowInsets(findViewById(R.id.raiz))

        findViewById<ImageView>(R.id.btn_regresar).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        val journalTitle = intent.getStringExtra("titulo").orEmpty()
        val journalSigla = intent.getStringExtra("sigla").orEmpty()
        val journalPortada = intent.getStringExtra("portada").orEmpty()

        if (journalTitle.isNotBlank()) {
            findViewById<TextView>(R.id.hdr_journal_title).text = journalTitle
        }
        if (journalSigla.isNotBlank()) {
            val siglaView = findViewById<TextView>(R.id.hdr_journal_sigla)
            siglaView.visibility = View.VISIBLE
            siglaView.text = journalSigla.uppercase()
        }
        val imgCover = findViewById<ImageView>(R.id.hdr_journal_cover)
        if (journalPortada.isNotBlank()) {
            Glide.with(imgCover)
                .load(journalPortada)
                .placeholder(R.drawable.ic_image_placeholder)
                .error(R.drawable.ic_image_placeholder)
                .into(imgCover)
        }

        vistaCarga = findViewById(R.id.layout_carga)
        vistaError = findViewById(R.id.layout_error)
        vistaVacio = findViewById(R.id.layout_vacio)
        textoEstado = findViewById(R.id.estado)
        spinnerAnio = findViewById(R.id.spinner_anio)

        val recycler = findViewById<RecyclerView>(R.id.lista)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adaptador

        findViewById<MaterialButton>(R.id.btn_reintentar).setOnClickListener { cargar() }
        findViewById<MaterialButton>(R.id.btn_limpiar_busqueda).setOnClickListener {
            spinnerAnio.setSelection(0)
        }

        cargar()
    }

    private fun cargar() {
        mostrarEstadoCarga()
        Api.cancelar(this, this)
        Api.get(this, this, "issues.php?j_id=${Uri.encode(id)}", { arr ->
            datosOriginales.clear()
            for (i in 0 until arr.length()) {
                arr.optJSONObject(i)?.let { datosOriginales.add(Issue.desde(it)) }
            }
            // Ordenar ediciones desde la más reciente a la más antigua
            datosOriginales.sortByDescending { it.anio.toIntOrNull() ?: 0 }
            configurarFiltroAnios()
            filtrarPorAnio(anioSeleccionado)
        }, { errorMsg ->
            mostrarEstadoError(errorMsg)
        })
    }

    private fun configurarFiltroAnios() {
        val aniosUnicos = datosOriginales.map { it.anio }
            .filter { it.isNotBlank() }
            .distinct()
            .sortedDescending()

        val listaFiltro = mutableListOf("Todos los años")
        listaFiltro.addAll(aniosUnicos)

        val spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            listaFiltro
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        spinnerAnio.adapter = spinnerAdapter
        spinnerAnio.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                anioSeleccionado = listaFiltro[position]
                filtrarPorAnio(anioSeleccionado)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun filtrarPorAnio(anio: String) {
        datosFiltrados.clear()
        if (anio == "Todos los años") {
            datosFiltrados.addAll(datosOriginales)
        } else {
            for (item in datosOriginales) {
                if (item.anio == anio) {
                    datosFiltrados.add(item)
                }
            }
        }
        adaptador.notifyDataSetChanged()
        actualizarVistas()
    }

    private fun actualizarVistas() {
        if (datosOriginales.isEmpty()) {
            mostrarEstadoVacio("No hay ediciones disponibles para esta revista.")
        } else if (datosFiltrados.isEmpty()) {
            mostrarEstadoVacio("No se encontraron ediciones para el año seleccionado.")
        } else {
            mostrarEstadoExito()
            textoEstado.text = "${datosFiltrados.size} ediciones disponibles"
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
