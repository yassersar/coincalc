package ir.coincalc

import android.app.Activity
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebView
import org.json.JSONObject

class MainActivity : Activity() {

    private lateinit var web: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        setContentView(web)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.addJavascriptInterface(Bridge(), "Android")
        web.loadUrl("file:///android_asset/index.html")
    }

    /** JS calls Android.fetchPrices(); the result comes back via window.onPrices(json). */
    inner class Bridge {
        @JavascriptInterface
        fun fetchPrices() {
            Thread {
                val json: String = try {
                    Prices.fetch().toString()
                } catch (e: Exception) {
                    JSONObject().put("error", e.message ?: "خطا در اتصال").toString()
                }
                runOnUiThread { web.evaluateJavascript("window.onPrices($json)", null) }
            }.start()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (web.canGoBack()) web.goBack() else super.onBackPressed()
    }
}
