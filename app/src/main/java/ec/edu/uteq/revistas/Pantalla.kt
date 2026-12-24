package ec.edu.uteq.revistas

import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

fun AppCompatActivity.aplicarWindowInsets(vistaRaiz: View) {
    ViewCompat.setOnApplyWindowInsetsListener(vistaRaiz) { v, windowInsets ->
        val insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
        v.setPadding(insets.left, insets.top, insets.right, insets.bottom)
        windowInsets
    }
}

fun formatearFechaAmigable(fechaRaw: String): String {
    if (fechaRaw.isBlank()) return ""
    return try {
        val partes = fechaRaw.take(10).split("-")
        if (partes.size == 3) {
            val anio = partes[0]
            val mes = partes[1].toIntOrNull() ?: 1
            val dia = partes[2].toIntOrNull() ?: 1
            val meses = arrayOf("ene.", "feb.", "mar.", "abr.", "may.", "jun.", "jul.", "ago.", "sep.", "oct.", "nov.", "dic.")
            val mesNombre = meses.getOrElse(mes - 1) { "" }
            "$dia $mesNombre $anio".trim()
        } else {
            fechaRaw
        }
    } catch (_: Exception) {
        fechaRaw
    }
}
