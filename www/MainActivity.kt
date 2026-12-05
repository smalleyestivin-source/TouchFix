package com.smalley.touchfix

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val blue = Color.rgb(30, 105, 220)
    private lateinit var content: LinearLayout

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun text(s: String, size: Float = 16f, color: Int = Color.rgb(27, 42, 65)) =
        TextView(this).apply { text = s; textSize = size; setTextColor(color); setPadding(dp(4), dp(8), dp(4), dp(8)) }
    private fun button(s: String, fn: () -> Unit) =
        Button(this).apply { text = s; isAllCaps = false; setOnClickListener { fn() } }

    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); home() }

    private fun page(title: String) {
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(24))
            setBackgroundColor(Color.rgb(247, 249, 253))
        }
        val scroll = ScrollView(this)
        scroll.addView(content)
        setContentView(scroll)
        content.addView(text("● TOUCHFIX", 14f, blue))
        content.addView(text(title, 28f))
    }

    private fun home() {
        page("Adaptación táctil")
        content.addView(text("Diagnostica la pantalla y prueba una compensación virtual en los bordes."))
        content.addView(text("ESTADO  •  Listo para probar", 14f, blue))
        content.addView(button("Abrir laboratorio táctil") { test() })
        content.addView(button("Activar servicio de accesibilidad") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })
        content.addView(button("Activar compensación de bordes") {
            getSharedPreferences("touchfix", MODE_PRIVATE).edit().putBoolean("enabled", true).apply()
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        })
        content.addView(button("Desactivar compensación") {
            getSharedPreferences("touchfix", MODE_PRIVATE).edit().putBoolean("enabled", false).apply()
            text("Preferencia guardada. Desactiva también el servicio TouchFix desde Accesibilidad.")
        })
        content.addView(text("La compensación inicial cubre bandas laterales del 16% y traduce los contactos a puntos interiores. Es experimental: puede alterar controles cercanos y no garantiza compatibilidad con juegos."))
        content.addView(text("IMPORTANTE: activa TouchFix en Ajustes > Accesibilidad. Android requiere que tú autorices este permiso."))
    }

    private fun test() {
        page("Laboratorio táctil")
        content.addView(text("Desliza por toda la cuadrícula. Las líneas azules indican los movimientos que Android recibió dentro de esta aplicación."))
        val view = TouchTestView(this)
        content.addView(view, LinearLayout.LayoutParams(-1, dp(420)))
        content.addView(button("Borrar prueba") { view.clear() })
        content.addView(button("Volver al inicio") { home() })
    }
}
