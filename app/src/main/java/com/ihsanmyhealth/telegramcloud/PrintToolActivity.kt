package com.ihsanmyhealth.telegramcloud

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Base64
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import java.io.File

class PrintToolActivity : ComponentActivity() {
    companion object {
        const val EXTRA_FILE_PATH = "extra_file_path"
        const val EXTRA_FILE_NAME = "extra_file_name"
        const val EXTRA_FILE_MIME = "extra_file_mime"
        const val EXTRA_HOSTED_URL = "extra_hosted_url"
        const val EXTRA_IS_DARK = "extra_is_dark"
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val webView = WebView(this)
        setContentView(webView)

        val settings: WebSettings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.allowFileAccess = true

        val filePath = intent.getStringExtra(EXTRA_FILE_PATH).orEmpty()
        val fileName = intent.getStringExtra(EXTRA_FILE_NAME).orEmpty()
        val fileMime = intent.getStringExtra(EXTRA_FILE_MIME).orEmpty().ifBlank { "application/octet-stream" }

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val f = if (filePath.isNotBlank()) File(filePath) else null
                if (f != null && f.exists() && f.isFile && f.length() <= 8L * 1024L * 1024L) {
                    runCatching {
                        val b64 = Base64.encodeToString(f.readBytes(), Base64.NO_WRAP)
                        val safeName = fileName.ifBlank { f.name }.replace("'", "\'")
                        val safeMime = fileMime.replace("'", "\'")
                        view?.evaluateJavascript("window.loadAndroidFileFromBase64('$safeName', '$safeMime', '$b64');", null)
                    }
                }
            }
        }
        webView.loadUrl("file:///android_asset/print_tool.html")
    }
}
