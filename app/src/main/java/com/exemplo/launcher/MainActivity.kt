package com.exemplo.launcher

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast

class MainActivity : Activity() {
    private val veloPackage = "COLOCA_AQUI_O_PACOTE_DO_VELO"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#111827"))
        }

        val btnVelo = Button(this).apply {
            text = "Abrir Velo"
            textSize = 24f
            setPadding(48, 28, 48, 28)
            setOnClickListener {
                val intent = packageManager.getLaunchIntentForPackage(veloPackage)
                if (intent != null) {
                    startActivity(intent)
                } else {
                    Toast.makeText(this@MainActivity, "Velo não instalado", Toast.LENGTH_SHORT).show()
                }
            }
        }

        layout.addView(btnVelo)
        setContentView(layout)
        btnVelo.requestFocus()
    }
}
