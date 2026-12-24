package ec.edu.uteq.revistas.adapters

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.text.HtmlCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import ec.edu.uteq.revistas.IssuesActivity
import ec.edu.uteq.revistas.R
import ec.edu.uteq.revistas.models.Revista

class RevistaAdapter(private val datos: List<Revista>) :
    RecyclerView.Adapter<RevistaAdapter.Holder>() {

    class Holder(p: View) : RecyclerView.ViewHolder(p) {
        val titulo: TextView = p.findViewById(R.id.titulo)
        val sigla: TextView = p.findViewById(R.id.sigla)
        val descripcion: TextView = p.findViewById(R.id.descripcion)
        val portada: ImageView = p.findViewById(R.id.portada)
    }

    override fun onCreateViewHolder(p: ViewGroup, t: Int): Holder = Holder(
        LayoutInflater.from(p.context).inflate(R.layout.item_revista, p, false)
    )

    override fun getItemCount() = datos.size

    override fun onBindViewHolder(h: Holder, pos: Int) {
        val x = datos[pos]
        h.titulo.text = x.nombre
        h.sigla.text = x.sigla.uppercase()
        val descLimpia = HtmlCompat.fromHtml(
            x.descripcion, HtmlCompat.FROM_HTML_MODE_LEGACY
        ).toString().trim()
        h.descripcion.text = if (descLimpia.isNotBlank()) descLimpia else "Sin descripción disponible"

        Glide.with(h.portada)
            .load(x.portada)
            .placeholder(R.drawable.ic_image_placeholder)
            .error(R.drawable.ic_image_placeholder)
            .into(h.portada)

        h.itemView.setOnClickListener {
            val i = Intent(it.context, IssuesActivity::class.java).apply {
                putExtra("journal_id", x.id)
                putExtra("titulo", x.nombre)
                putExtra("sigla", x.sigla)
                putExtra("portada", x.portada)
                putExtra("descripcion", descLimpia)
            }
            it.context.startActivity(i)
        }
    }
}
