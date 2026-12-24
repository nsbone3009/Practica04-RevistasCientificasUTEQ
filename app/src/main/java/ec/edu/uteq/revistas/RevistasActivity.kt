package ec.edu.uteq.revistas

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
import ec.edu.uteq.revistas.adapters.RevistaAdapter
import ec.edu.uteq.revistas.api.Api
import ec.edu.uteq.revistas.models.Revista

class RevistasActivity : AppCompatActivity() {
    private val datosOriginales = mutableListOf<Revista>()
    private val datosFiltrados = mutableListOf<Revista>()
    private val adaptador = RevistaAdapter(datosFiltrados)

    private lateinit var vistaCarga: View
    private lateinit var vistaError: View
    private lateinit var vistaVacio: View
    private lateinit var textoEstado: TextView
    private lateinit var inputBuscar: EditText
    private lateinit var btnLimpiarTexto: ImageView

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        setContentView(R.layout.activity_lista)
        aplicarWindowInsets(findViewById(R.id.raiz))

        vistaCarga = findViewById(R.id.layout_carga)
        vistaError = findViewById(R.id.layout_error)
        vistaVacio = findViewById(R.id.layout_vacio)
        textoEstado = findViewById(R.id.estado)
        inputBuscar = findViewById(R.id.input_buscar)
        btnLimpiarTexto = findViewById(R.id.btn_limpiar_texto)

        val recycler = findViewById<RecyclerView>(R.id.lista)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adaptador

        findViewById<ImageView>(R.id.btn_actualizar).setOnClickListener { cargar() }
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
        Api.get(this, this, "journals.php", { arr ->
            datosOriginales.clear()
            for (i in 0 until arr.length()) {
                arr.optJSONObject(i)?.let { datosOriginales.add(Revista.desde(it)) }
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
                if (item.nombre.lowercase().contains(q) || item.sigla.lowercase().contains(q)) {
                    datosFiltrados.add(item)
                }
            }
        }
        adaptador.notifyDataSetChanged()
        actualizarVistas()
    }

    private fun actualizarVistas() {
        if (datosOriginales.isEmpty()) {
            mostrarEstadoVacio("No hay revistas disponibles.")
        } else if (datosFiltrados.isEmpty()) {
            mostrarEstadoVacio("No se encontraron revistas que coincidan con la búsqueda.")
        } else {
            mostrarEstadoExito()
            textoEstado.text = "${datosFiltrados.size} revistas"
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
