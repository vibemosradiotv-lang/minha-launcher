package com.exemplo.launcher

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private val veloPackage = "com.global.veloplaytv"
    private val youtubePackage = "org.smarttube.stable"
    private val rpcUrl =
                       "https://" + "deccsfhcefdsdcvvmaej" + ".supabase.co" + "/rest/v1/rpc/validar_acesso_launcher"


    private val apiKey = "sb_publishable_S-rPcaCmbayg_ZKtFT_QQw_K2kpn2Ze"

    private lateinit var txtStatus: TextView
    private lateinit var inputSenha: EditText
    private lateinit var btnEntrar: Button
    private lateinit var btnVelo: Button
    private lateinit var btnYoutube: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("launcher_auth", MODE_PRIVATE)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(80, 48, 80, 48)
            setBackgroundColor(Color.parseColor("#111827"))
        }

        txtStatus = TextView(this).apply {
            text = "Escreve a palavra-passe"
            textSize = 22f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(16, 8, 16, 24)
        }

        inputSenha = EditText(this).apply {
            hint = "Palavra-passe"
            setText(prefs.getString("senha", ""))
            setSingleLine(true)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
        }

        btnEntrar = Button(this).apply {
            text = "Entrar"
            textSize = 20f
            setOnClickListener {
                validarSenha(inputSenha.text.toString().trim(), silencioso = false)
            }
        }

        btnVelo = criarBotaoApp("Abrir Velo", veloPackage, "Velo não instalado")
        btnYoutube = criarBotaoApp("YouTube sem anúncios", youtubePackage, "SmartTube não instalado")

        layout.addView(txtStatus)
        layout.addView(inputSenha)
        layout.addView(btnEntrar)
        layout.addView(btnVelo)
        layout.addView(btnYoutube)
        setContentView(layout)
    }

    private fun criarBotaoApp(titulo: String, pacote: String, erro: String): Button {
        return Button(this).apply {
            text = titulo
            textSize = 24f
            visibility = View.GONE
            setPadding(48, 28, 48, 28)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = 20
            }
            setOnClickListener {
                val intent = packageManager.getLaunchIntentForPackage(pacote)
                if (intent != null) {
                    startActivity(intent)
                } else {
                    Toast.makeText(this@MainActivity, erro, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        val salva = getSharedPreferences("launcher_auth", MODE_PRIVATE)
            .getString("senha", "")
            .orEmpty()
        if (salva.isNotEmpty()) {
            validarSenha(salva, silencioso = true)
        }
    }

    private fun validarSenha(senha: String, silencioso: Boolean) {
        if (senha.isEmpty()) {
            txtStatus.text = "Escreve a palavra-passe."
            return
        }
        if (!silencioso) {
            txtStatus.text = "A verificar..."
        }
        thread {
            try {
                val body = JSONObject().put("p_senha", senha).toString().toByteArray(Charsets.UTF_8)
                val conn = (URL(rpcUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    connectTimeout = 6000
                    readTimeout = 6000
                    setRequestProperty("apikey", apiKey)
                    setRequestProperty("Content-Type", "application/json")
                }
                conn.outputStream.use { it.write(body) }
                val code = conn.responseCode
                val resp = (if (code in 200..299) conn.inputStream else conn.errorStream)
                    .bufferedReader()
                    .use { it.readText() }
                    .trim()
                conn.disconnect()

                val autorizado = code in 200..299 && resp == "true"
                runOnUiThread {
                    if (autorizado) {
                        getSharedPreferences("launcher_auth", MODE_PRIVATE)
                            .edit()
                            .putString("senha", senha)
                            .apply()
                        txtStatus.visibility = View.GONE
                        inputSenha.visibility = View.GONE
                        btnEntrar.visibility = View.GONE
                        btnVelo.visibility = View.VISIBLE
                        btnYoutube.visibility = View.VISIBLE
                        btnVelo.requestFocus()
                    } else {
                        btnVelo.visibility = View.GONE
                        btnYoutube.visibility = View.GONE
                        txtStatus.visibility = View.VISIBLE
                        inputSenha.visibility = View.VISIBLE
                        btnEntrar.visibility = View.VISIBLE
                        txtStatus.text = "Palavra-passe inválida ou desativada."
                    }
                }
            } catch (_: Exception) {
                runOnUiThread {
                    btnVelo.visibility = View.GONE
                    btnYoutube.visibility = View.GONE
                    txtStatus.visibility = View.VISIBLE
                    inputSenha.visibility = View.VISIBLE
                    btnEntrar.visibility = View.VISIBLE
                    txtStatus.text = "Sem ligação à internet."
                }
            }
        }
    }
}
