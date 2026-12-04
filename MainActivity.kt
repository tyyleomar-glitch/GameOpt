package com.gameopt.app

import android.app.Activity
import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.view.Display
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONObject
import kotlin.math.roundToInt

class MainActivity : Activity() {
    private lateinit var webView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        @Suppress("DEPRECATION")
        window.statusBarColor = android.graphics.Color.rgb(10, 14, 23)
        @Suppress("DEPRECATION")
        window.navigationBarColor = android.graphics.Color.rgb(10, 14, 23)

        webView = WebView(this)
        webView.setBackgroundColor(android.graphics.Color.rgb(10, 14, 23))
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.allowFileAccess = true
        webView.settings.allowContentAccess = false
        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                super.onPageFinished(view, url)
                injectNativePanel()
            }
        }
        webView.addJavascriptInterface(DeviceBridge(this), "GameOptNative")
        setContentView(webView)
        webView.loadUrl("file:///android_asset/index.html")
    }

    private fun injectNativePanel() {
        val script = """
          (() => {
            if (document.getElementById('gameopt-native-device')) return;
            const box = document.createElement('section');
            box.id = 'gameopt-native-device';
            box.style.cssText = 'margin:12px 0;padding:13px;border:1px solid #1f6470;border-radius:14px;background:#10212b;color:#e5e7eb;font:13px system-ui;';
            box.innerHTML = '<div style="font-weight:800;color:#00f0ff;margin-bottom:7px">DATOS NATIVOS DEL TELÉFONO</div><div id="go-native-values">Consultando Android…</div><div style="margin-top:8px;color:#fbbf24;font-size:12px">Los FPS de otros juegos no son accesibles de forma universal para aplicaciones normales.</div>';
            const app = document.querySelector('.app') || document.body;
            app.insertBefore(box, app.children[1] || null);
            const update = () => {
              try {
                const d = JSON.parse(GameOptNative.getDeviceMetrics());
                document.getElementById('go-native-values').innerHTML =
                  '<div>Pantalla: <b>' + d.refreshRate + ' Hz</b></div>' +
                  '<div>RAM disponible: <b>' + d.availableRamMb + ' MB</b> de ' + d.totalRamMb + ' MB</div>' +
                  '<div>Temperatura del sistema: <b>' + d.thermalStatus + '</b></div>' +
                  '<div>Dispositivo: <b>' + d.device + '</b> · Android ' + d.android + '</div>';
              } catch(e) { document.getElementById('go-native-values').textContent = 'No se pudieron leer los datos nativos.'; }
            };
            update();
            setInterval(update, 5000);
          })();
        """.trimIndent()
        webView.evaluateJavascript(script, null)
    }

    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }

    class DeviceBridge(private val context: Context) {
        @JavascriptInterface
        fun getDeviceMetrics(): String {
            val out = JSONObject()
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val mem = ActivityManager.MemoryInfo()
            am.getMemoryInfo(mem)
            val refresh = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                context.display?.refreshRate ?: 0f
            } else {
                @Suppress("DEPRECATION")
                (context.getSystemService(Context.WINDOW_SERVICE) as WindowManager).defaultDisplay.refreshRate
            }
            val thermal = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
                when (pm.currentThermalStatus) {
                    PowerManager.THERMAL_STATUS_NONE -> "Normal"
                    PowerManager.THERMAL_STATUS_LIGHT -> "Leve"
                    PowerManager.THERMAL_STATUS_MODERATE -> "Moderado"
                    PowerManager.THERMAL_STATUS_SEVERE -> "Alto"
                    PowerManager.THERMAL_STATUS_CRITICAL -> "Crítico"
                    PowerManager.THERMAL_STATUS_EMERGENCY -> "Emergencia"
                    PowerManager.THERMAL_STATUS_SHUTDOWN -> "Apagado por temperatura"
                    else -> "No disponible"
                }
            } else "No disponible en esta versión de Android"
            out.put("refreshRate", (refresh * 10).roundToInt() / 10.0)
            out.put("availableRamMb", mem.availMem / (1024 * 1024))
            out.put("totalRamMb", mem.totalMem / (1024 * 1024))
            out.put("thermalStatus", thermal)
            out.put("device", "${Build.MANUFACTURER} ${Build.MODEL}")
            out.put("android", Build.VERSION.RELEASE)
            return out.toString()
        }
    }
}
