package ec.edu.uteq.revistas

import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import ec.edu.uteq.revistas.api.Enlaces

class HtmlActivity : AppCompatActivity() {
    private lateinit var web: WebView
    private lateinit var vistaCarga: View
    private lateinit var vistaError: View
    private lateinit var btnDescargarPdf: MaterialButton
    private lateinit var barAccionesInferior: View

    private var urlActual: String = ""
    private var pdfUrl: String = ""

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        urlActual = intent.getStringExtra("url").orEmpty()
        val titulo = intent.getStringExtra("titulo").orEmpty()
        pdfUrl = intent.getStringExtra("pdf_url").orEmpty()

        if (!Enlaces.seguro(urlActual)) {
            finish()
            return
        }

        setContentView(R.layout.activity_html)
        aplicarWindowInsets(findViewById(R.id.raiz))

        findViewById<ImageView>(R.id.btn_regresar).setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        if (titulo.isNotBlank()) {
            val barTitulo = findViewById<View>(R.id.bar_articulo_titulo)
            val txtTitulo = findViewById<TextView>(R.id.txt_articulo_titulo)
            barTitulo.visibility = View.VISIBLE
            txtTitulo.text = titulo
        }

        vistaCarga = findViewById(R.id.layout_carga)
        vistaError = findViewById(R.id.layout_error)
        barAccionesInferior = findViewById(R.id.bar_acciones_inferior)
        btnDescargarPdf = findViewById(R.id.btn_descargar_pdf)
        web = findViewById(R.id.web_view)

        if (pdfUrl.isNotBlank() && Enlaces.seguro(pdfUrl)) {
            barAccionesInferior.visibility = View.VISIBLE
            btnDescargarPdf.setOnClickListener {
                Enlaces.descargar(this, pdfUrl)
            }
        } else {
            barAccionesInferior.visibility = View.GONE
        }

        findViewById<MaterialButton>(R.id.btn_reintentar).setOnClickListener {
            cargarWeb()
        }

        web.settings.apply {
            javaScriptEnabled = false
            allowFileAccess = false
            allowContentAccess = false
            builtInZoomControls = true
            displayZoomControls = false
        }

        web.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView, request: WebResourceRequest
            ): Boolean {
                return !Enlaces.seguro(request.url.toString())
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                mostrarCarga()
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                mostrarExito()
            }

            override fun onReceivedError(
                view: WebView?, request: WebResourceRequest?, error: WebResourceError?
            ) {
                super.onReceivedError(view, request, error)
                mostrarError()
            }
        }

        cargarWeb()
    }

    private fun cargarWeb() {
        mostrarCarga()
        web.loadUrl(urlActual)
    }

    private fun mostrarCarga() {
        vistaCarga.visibility = View.VISIBLE
        vistaError.visibility = View.GONE
        web.visibility = View.INVISIBLE
    }

    private fun mostrarExito() {
        vistaCarga.visibility = View.GONE
        vistaError.visibility = View.GONE
        web.visibility = View.VISIBLE
    }

    private fun mostrarError() {
        vistaCarga.visibility = View.GONE
        vistaError.visibility = View.VISIBLE
        web.visibility = View.GONE
    }

    override fun onDestroy() {
        if (::web.isInitialized) {
            web.stopLoading()
            web.destroy()
        }
        super.onDestroy()
    }
}
