package com.example.projek_rafiraka.Home

import android.os.Build
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.example.projek_rafiraka.R
import com.google.android.material.appbar.AppBarLayout

class WebViewActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var appBar: AppBarLayout

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_web_view)

        // 1. Inisialisasi Komponen Layout
        val toolbar: Toolbar = findViewById(R.id.toolbar)
        appBar = findViewById(R.id.appBar)
        webView = findViewById(R.id.webView)

        // 2. Mengaktifkan Toolbar (setSupportActionBar)
        setSupportActionBar(toolbar)
        supportActionBar?.apply {
            title = "Web Merdeka"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        // Action klik tombol back panah di Toolbar
        toolbar.setNavigationOnClickListener {
            onBackPressed()
        }

        // 3. Konfigurasi WebView
        webView.webViewClient = WebViewClient()
        webView.settings.javaScriptEnabled = true
        webView.loadUrl("https://id.wikipedia.org")

        // 4. Menyembunyikan/menampilkan Toolbar saat scroll web (setOnScrollChangeListener)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            webView.setOnScrollChangeListener { _, _, scrollY, _, oldScrollY ->
                if (scrollY > oldScrollY) {
                    appBar.setExpanded(false, true) // Sembunyikan toolbar
                } else if (scrollY < oldScrollY) {
                    appBar.setExpanded(true, true) // Tampilkan toolbar
                }
            }
        }
    }

    // 5. Mengaktifkan/mengambil alih tombol back (onBackPressed)
    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack() // Kembali ke halaman web sebelumnya
        } else {
            super.onBackPressed() // Keluar dari activity
        }
    }
}