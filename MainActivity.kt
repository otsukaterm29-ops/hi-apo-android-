package com.hiapo.client

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.webkit.*
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature

class MainActivity : ComponentActivity() {
    private lateinit var web: WebView
    private lateinit var status: TextView
    private val discord = "https://discord.com"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8,8,8)
        window.navigationBarColor = android.graphics.Color.rgb(8,8,8)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xFF080808.toInt())
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(18, 12, 18, 12)
            setBackgroundColor(0xFF080808.toInt())
        }
        val brand = TextView(this).apply {
            text = "HI APO  /  DISCORD"
            textSize = 17f
            setTextColor(0xFFFFFFFF.toInt())
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
        val reload = Button(this).apply {
            text = "↻"
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(0xFF222222.toInt())
            setOnClickListener { web.reload() }
        }
        header.addView(brand, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(reload)
        page.addView(header)

        status = TextView(this).apply {
            text = "Starting Discord Web…"
            textSize = 11f
            setTextColor(0xFFAAAAAA.toInt())
            setPadding(18, 5, 18, 8)
        }
        page.addView(status)

        web = WebView(this)
        web.setBackgroundColor(0xFF111111.toInt())
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.databaseEnabled = true
        web.settings.mediaPlaybackRequiresUserGesture = false
        web.settings.javaScriptCanOpenWindowsAutomatically = true
        web.settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        web.settings.userAgentString = web.settings.userAgentString
            .replace("; wv", "").replace(" Version/4.0", "")
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true)

        web.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(request: PermissionRequest) {
                val origin = request.origin?.toString().orEmpty()
                if (origin.startsWith(discord) &&
                    ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                    request.grant(request.resources)
                } else request.deny()
            }
        }
        web.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                status.text = "Loading Discord Web…"
            }
            override fun onPageFinished(view: WebView?, url: String?) {
                status.text = if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT))
                    "Discord loaded • Hi Apo bridge available (DSP routing not yet verified)"
                else "Discord loaded • This WebView lacks document-start injection"
            }
        }
        page.addView(web, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(page)

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 41)
        }

        // Only inject the original app-owned bootstrap. The extension bundle is kept as a reference
        // asset; extension APIs are not available inside WebView and must not be faked.
        if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
            WebViewCompat.addDocumentStartJavaScript(
                web,
                "window.__HIAPO_CLIENT__ = true; window.dispatchEvent(new Event('hiapo-client-ready'));",
                setOf("https://discord.com")
            )
        }
        web.loadUrl("https://discord.com/app")

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (::web.isInitialized && web.canGoBack()) web.goBack() else finish()
            }
        })
    }

    override fun onDestroy() {
        if (::web.isInitialized) {
            web.stopLoading()
            web.destroy()
        }
        super.onDestroy()
    }
}
