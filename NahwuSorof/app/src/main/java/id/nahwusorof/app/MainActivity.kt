package id.nahwusorof.app

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewTreeObserver
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.webkit.WebViewAssetLoader
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    // Layar awal (ikon) ditahan sampai halaman siap, supaya tidak ada kedipan sebelum animasi pembuka.
    private var halamanSiap = false

    private lateinit var kosakataClient: KosakataClient
    private var sudahDitutup = false

    // Jembatan supaya halaman di WebView bisa meminta data ke kode Java.
    inner class JembatanKosakata {
        @JavascriptInterface
        fun muat() {
            kosakataClient.muat { json, sumber ->
                if (!sudahDitutup) {
                    webView.evaluateJavascript(
                        "terimaKosakata($json, ${JSONObject.quote(sumber)})", null
                    )
                }
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Menyajikan file di folder assets lewat alamat https lokal,
        // supaya penyimpanan progres (localStorage) tetap aman dan stabil.
        val assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()

        webView = WebView(this).apply {
            setBackgroundColor(Color.parseColor("#1D1C15"))
        }
        setContentView(webView)

        val konten = findViewById<View>(android.R.id.content)
        konten.viewTreeObserver.addOnPreDrawListener(object : ViewTreeObserver.OnPreDrawListener {
            override fun onPreDraw(): Boolean {
                if (!halamanSiap) return false
                konten.viewTreeObserver.removeOnPreDrawListener(this)
                return true
            }
        })
        // Batas tunggu, kalau jaringan lambat saat memuat font.
        konten.postDelayed({ halamanSiap = true }, 1500)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            textZoom = 100
        }

        kosakataClient = KosakataClient(this)
        webView.addJavascriptInterface(JembatanKosakata(), "AndroidKosakata")

        webView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView,
                request: WebResourceRequest
            ): WebResourceResponse? = assetLoader.shouldInterceptRequest(request.url)

            override fun onPageFinished(view: WebView, url: String) {
                halamanSiap = true
            }
        }

        // Tombol kembali Android: mundur satu langkah di dalam aplikasi dulu (fungsi ab() di index.html).
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                webView.evaluateJavascript("(typeof ab==='function')?ab():false") { result ->
                    if (result != "true") {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        })

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState)
        } else {
            webView.loadUrl("https://appassets.androidplatform.net/assets/index.html")
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        webView.saveState(outState)
    }

    override fun onDestroy() {
        sudahDitutup = true
        kosakataClient.tutup()
        webView.destroy()
        super.onDestroy()
    }
}
