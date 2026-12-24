package ec.edu.uteq.revistas.adapters

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.button.MaterialButton
import ec.edu.uteq.revistas.PubsActivity
import ec.edu.uteq.revistas.R
import ec.edu.uteq.revistas.formatearFechaAmigable
import ec.edu.uteq.revistas.models.Issue

class IssueAdapter(private val datos: List<Issue>) :
    RecyclerView.Adapter<IssueAdapter.Holder>() {

    class Holder(p: View) : RecyclerView.ViewHolder(p) {
        val titulo: TextView = p.findViewById(R.id.titulo)
        val meta: TextView = p.findViewById(R.id.meta)
        val fecha: TextView = p.findViewById(R.id.fecha)
        val doi: TextView = p.findViewById(R.id.doi)
        val portada: ImageView = p.findViewById(R.id.portada)
        val btnVerArticulos: MaterialButton? = p.findViewById(R.id.btn_ver_articulos)
    }

    override fun onCreateViewHolder(p: ViewGroup, t: Int) = Holder(
        LayoutInflater.from(p.context).inflate(R.layout.item_issue, p, false)
    )

    override fun getItemCount() = datos.size

    override fun onBindViewHolder(h: Holder, pos: Int) {
        val x = datos[pos]
        val volNum = if (x.volumen.isNotBlank() && x.numero.isNotBlank()) {
            "Vol. ${x.volumen} · Núm. ${x.numero}"
        } else if (x.volumen.isNotBlank()) {
            "Vol. ${x.volumen}"
        } else {
            x.titulo
        }
        h.titulo.text = volNum
        h.meta.text = if (x.anio.isNotBlank()) "Año ${x.anio}" else x.titulo
        val fechaFormateada = formatearFechaAmigable(x.fecha)
        h.fecha.text = if (fechaFormateada.isNotBlank()) fechaFormateada else "Fecha no especificada"

        if (x.doi.isNotBlank()) {
            h.doi.visibility = View.VISIBLE
            h.doi.text = x.doi
            h.doi.setOnClickListener {
                val clipboard = it.context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("DOI", x.doi)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(it.context, "DOI copiado al portapapeles", Toast.LENGTH_SHORT).show()
            }
        } else {
            h.doi.visibility = View.GONE
        }

        Glide.with(h.portada)
            .load(x.portada)
            .placeholder(R.drawable.ic_image_placeholder)
            .error(R.drawable.ic_image_placeholder)
            .into(h.portada)

        val abrirPubs = View.OnClickListener {
            val i = Intent(it.context, PubsActivity::class.java).apply {
                putExtra("issue_id", x.id)
                putExtra("titulo", volNum)
                putExtra("volumen", x.volumen)
                putExtra("numero", x.numero)
                putExtra("anio", x.anio)
            }
            it.context.startActivity(i)
        }

        h.itemView.setOnClickListener(abrirPubs)
        h.btnVerArticulos?.setOnClickListener(abrirPubs)
    }
}
