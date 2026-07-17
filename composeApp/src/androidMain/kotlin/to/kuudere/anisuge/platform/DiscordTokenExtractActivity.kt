package com.r3ap3redit.anisurgex.platform

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Toast

class DiscordTokenExtractActivity : Activity() {

    private var webView: WebView? = null
    private var extracted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#36393f"))
        }

        val webContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
            )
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
        webContainer.addView(progressBar)
        webContainer.addView(webView)
        root.addView(webContainer)

        // Floating buttons container pinned to top-right
        val fabContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL or Gravity.END
            val params = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
            )
            params.gravity = Gravity.TOP or Gravity.END
            params.topMargin = dp(12)
            params.rightMargin = dp(12)
            layoutParams = params
        }

        val cancelBtn = createFab("✕ Cancel", Color.parseColor("#ED4245"))
        cancelBtn.setOnClickListener {
            finishWithCancel()
        }

        val extractBtn = createFab("Extract Now", Color.parseColor("#5865F2"))
        extractBtn.setOnClickListener {
            forceExtractToken()
        }

        fabContainer.addView(extractBtn)
        fabContainer.addView(cancelBtn)

        root.addView(fabContainer)
        setContentView(root)
        webView.loadUrl("https://discord.com/login")
    }

    private fun createFab(text: String, color: Int): Button {
        val bg = GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(20).toFloat()
        }

        return Button(this).apply {
            this.text = text
            setTextColor(Color.WHITE)
            textSize = 11f
            background = bg
            isAllCaps = true
            setPadding(dp(16), dp(8), dp(16), dp(8))
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT,
            )
            params.setMargins(dp(6), 0, dp(6), 0)
            layoutParams = params
            setShadowLayer(8f, 0f, 2f, Color.parseColor("#40000000"))
            elevation = dp(4).toFloat()
        }
    }

    private fun forceExtractToken() {
        val js = """
        (function() {
            function tryGrab() {
                try {
                    var t = window.localStorage.getItem('token');
                    if (t) {
                        if (t.startsWith('"')) t = JSON.parse(t);
                        AnisurgeBridge.onToken(t);
                        return true;
                    }
                } catch(e) {}
                try {
                    var c = window.localStorage.getItem('multiAccountStore');
                    if (c) {
                        var p = JSON.parse(c);
                        var users = p._state?.users || {};
                        for (var id in users) {
                            var tok = users[id]?.token;
                            if (tok && tok.length > 30) {
                                AnisurgeBridge.onToken(tok);
                                return true;
                            }
                        }
                    }
                } catch(e) {}
                return false;
            }
            var found = tryGrab();
            if (!found) {
                var d = document.createElement('div');
                d.style.cssText = 'position:fixed;top:50%;left:50%;transform:translate(-50%,-50%);background:#2f3136;color:#b9bbbe;padding:20px 28px;border-radius:10px;z-index:99999;font-family:sans-serif;font-size:14px;text-align:center;border:1px solid #5865F2';
                d.innerHTML = '<p style="margin:0 0 8px">No token found.<br>Make sure you are logged into Discord first.</p><p style="margin:0;font-size:11px;color:#ed4245">Try logging in, then tap "Extract Now" again.</p>';
                document.body.appendChild(d);
                setTimeout(function() { d.remove(); }, 5000);
            }
        })();
        """.trimIndent()
        webView?.evaluateJavascript(js, null)
    }

    private fun finishWithCancel() {
        val result = Intent().apply { putExtra(RESULT_TOKEN_KEY, "") }
        setResult(Activity.RESULT_CANCELED, result)
        finish()
    }

    private fun injectTokenExtraction() {
        val js = """
        (function() {
            if (window.__anisurge_tokenInjected) return;
            window.__anisurge_tokenInjected = true;

            function tryExtractToken() {
                try {
                    var token = window.localStorage.getItem('token');
                    if (token && token.startsWith('"')) token = JSON.parse(token);
                    if (token && token.length > 30) {
                        AnisurgeBridge.onToken(token);
                        return;
                    }
                } catch(e) {}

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
            }

            tryExtractToken();
            var pollCount = 0;
            var interval = setInterval(function() {
                tryExtractToken();
                pollCount++;
                if (pollCount > 180) clearInterval(interval);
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
                val result = Intent().apply { putExtra(RESULT_TOKEN_KEY, token) }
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
            finishWithCancel()
        }
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics,
        ).toInt()
    }

    companion object {
        private const val TAG = "DiscordTokenExtract"
        const val RESULT_TOKEN_KEY = "discord_token"
        const val REQUEST_CODE = 42069
    }
}