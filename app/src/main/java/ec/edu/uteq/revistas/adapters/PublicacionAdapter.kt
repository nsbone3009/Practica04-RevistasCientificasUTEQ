package ec.edu.uteq.revistas.adapters

import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.text.HtmlCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import ec.edu.uteq.revistas.HtmlActivity
import ec.edu.uteq.revistas.R
import ec.edu.uteq.revistas.api.Enlaces
import ec.edu.uteq.revistas.formatearFechaAmigable
import ec.edu.uteq.revistas.models.Publicacion

class PublicacionAdapter(private val datos: List<Publicacion>) :
    RecyclerView.Adapter<PublicacionAdapter.Holder>() {

    class Holder(p: View) : RecyclerView.ViewHolder(p) {
        val titulo: TextView = p.findViewById(R.id.titulo)
        val seccion: TextView = p.findViewById(R.id.seccion)
        val autores: TextView = p.findViewById(R.id.autores)
        val fecha: TextView = p.findViewById(R.id.fecha)
        val doi: TextView = p.findViewById(R.id.doi)
        val pdf: MaterialButton = p.findViewById(R.id.pdf)
        val html: MaterialButton = p.findViewById(R.id.html)
    }

    override fun onCreateViewHolder(p: ViewGroup, t: Int) = Holder(
        LayoutInflater.from(p.context).inflate(R.layout.item_pub, p, false)
    )

    override fun getItemCount() = datos.size

    override fun onBindViewHolder(h: Holder, pos: Int) {
        val x = datos[pos]
        h.titulo.text = x.titulo

        if (x.seccion.isNotBlank()) {
            h.seccion.visibility = View.VISIBLE
            h.seccion.text = x.seccion.uppercase()
        } else {
            h.seccion.visibility = View.VISIBLE
            h.seccion.text = "ARTÍCULO CIENTÍFICO"
        }

        h.autores.text = if (x.autores.isNotBlank()) x.autores else "Autor no especificado"
        val fechaFormateada = formatearFechaAmigable(x.fecha)
        h.fecha.text = if (fechaFormateada.isNotBlank()) fechaFormateada else "Sin fecha"

        if (x.doi.isNotBlank()) {
            h.doi.visibility = View.VISIBLE
            h.doi.text = "DOI"
            h.doi.setOnClickListener {
                val clipboard = it.context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("DOI", x.doi)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(it.context, "DOI copiado al portapapeles: ${x.doi}", Toast.LENGTH_SHORT).show()
            }
        } else {
            h.doi.visibility = View.GONE
        }

        val tienePdf = x.pdf.isNotBlank()
        val tieneHtml = x.html.isNotBlank()

        h.pdf.isEnabled = tienePdf
        h.pdf.alpha = if (tienePdf) 1.0f else 0.4f
        h.pdf.setOnClickListener { Enlaces.descargar(it.context, x.pdf) }

        h.html.isEnabled = tieneHtml
        h.html.alpha = if (tieneHtml) 1.0f else 0.4f
        h.html.setOnClickListener {
            val i = Intent(it.context, HtmlActivity::class.java).apply {
                putExtra("url", x.html)
                putExtra("titulo", x.titulo)
                putExtra("pdf_url", x.pdf)
            }
            it.context.startActivity(i)
        }

        h.itemView.setOnClickListener {
            if (x.resumen.isNotBlank()) {
                val resumenTexto = HtmlCompat.fromHtml(
                    x.resumen,
                    HtmlCompat.FROM_HTML_MODE_LEGACY
                ).toString().trim()

                AlertDialog.Builder(it.context)
                    .setTitle(x.titulo)
                    .setMessage(resumenTexto)
                    .setPositiveButton("Cerrar", null)
                    .show()
            }
        }
    }
}
