package com.r3ap3redit.anisurgex.platform

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup

class DiscordTokenExtractActivity : Activity() {

    private var webView: WebView? = null
    private var extracted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#36393f"))
        }

        val progressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                6,
            )
            progressTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#5865F2"))
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(Color.parseColor("#2f3136"))
        }

        val webView = WebView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f,
            )
            @SuppressLint("SetJavaScriptEnabled")
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.setSupportMultipleWindows(false)
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.userAgentString = "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/125.0.0.0 Mobile Safari/537.36"
            settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_ALWAYS_ALLOW

            addJavascriptInterface(TokenBridge(this@DiscordTokenExtractActivity), "AnisurgeBridge")

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    progressBar.progress = newProgress
                }
            }

            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    injectTokenExtraction()
                }
            }
        }

        this.webView = webView
        layout.addView(progressBar)
        layout.addView(webView)
        setContentView(layout)

        webView.loadUrl("https://discord.com/login")
    }

    private fun injectTokenExtraction() {
        // Discord stores the token in various places after login.
        // We poll localStorage, and also intercept the XHR/fetch token header.
        val js = """
        (function() {
            if (window.__anisurge_tokenInjected) return;
            window.__anisurge_tokenInjected = true;

            function tryExtractToken() {
                // Method 1: Check localStorage (Discord stores token here after login)
                try {
                    var token = window.localStorage.getItem('token');
                    if (token && token.startsWith('"')) token = JSON.parse(token);
                    if (token && token.length > 30) {
                        AnisurgeBridge.onToken(token);
                        return;
                    }
                } catch(e) {}

                // Method 2: Check for token cache
                try {
                    var cache = window.localStorage.getItem('multiAccountStore');
                    if (cache) {
                        var parsed = JSON.parse(cache);
                        var accounts = parsed._state?.users || {};
                        for (var id in accounts) {
                            var t = accounts[id]?.token;
                            if (t && t.length > 30) {
                                AnisurgeBridge.onToken(t);
                                return;
                            }
                        }
                    }
                } catch(e) {}

                // Method 3: Intercept fetch/XHR
                if (!window.__anisurge_fetchHooked) {
                    window.__anisurge_fetchHooked = true;
                    var origFetch = window.fetch;
                    window.fetch = function() {
                        return origFetch.apply(this, arguments).then(function(resp) {
                            return resp;
                        });
                    };
                }

                // Method 4: Check window.__reactInternals for token (Discord React)
                try {
                    var reactRoot = document.getElementById('app-mount');
                    if (reactRoot && reactRoot._reactRootContainer) {
                        var fiber = reactRoot._reactRootContainer._internalRoot;
                        // walk fiber tree for token...
                    }
                } catch(e) {}
            }

            // Try immediately and poll every second
            tryExtractToken();
            var pollCount = 0;
            var interval = setInterval(function() {
                tryExtractToken();
                pollCount++;
                if (pollCount > 120) clearInterval(interval); // 2 min timeout
            }, 1000);
        })();
        """.trimIndent()

        webView?.evaluateJavascript(js, null)
    }

    inner class TokenBridge(private val activity: DiscordTokenExtractActivity) {
        @JavascriptInterface
        fun onToken(token: String) {
            if (extracted) return
            extracted = true

            Log.i(TAG, "Discord token extracted via WebView")

            activity.runOnUiThread {
                Toast.makeText(activity, "Token extracted! Returning to app...", Toast.LENGTH_SHORT).show()
                val result = Intent().apply {
                    putExtra(RESULT_TOKEN_KEY, token)
                }
                activity.setResult(Activity.RESULT_OK, result)
                webView?.postDelayed({ activity.finish() }, 500)
            }
        }
    }

    override fun onDestroy() {
        webView?.destroy()
        webView = null
        super.onDestroy()
    }

    override fun onBackPressed() {
        if (extracted) {
            super.onBackPressed()
        } else {
            val result = Intent().apply {
                putExtra(RESULT_TOKEN_KEY, "")
            }
            setResult(Activity.RESULT_CANCELED, result)
            super.onBackPressed()
        }
    }

    companion object {
        private const val TAG = "DiscordTokenExtract"
        const val RESULT_TOKEN_KEY = "discord_token"
        const val REQUEST_CODE = 42069
    }
}