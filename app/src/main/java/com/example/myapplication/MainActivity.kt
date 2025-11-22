package com.example.myapplication
import okhttp3.*
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.IOException


class MainActivity : AppCompatActivity() {
    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        val textV = findViewById<TextView>(R.id.textView)
        sendToServer("Priv") { result ->
            runOnUiThread {
                textV.text = result
            }
        }

    }

    private fun sendToServer(input: String, callback: (String) -> Unit) {
        val url = "http://192.168.0.10:5000/random" // Для эмулятора Android Studio, иначе IP сервера
        val formBody = FormBody.Builder()
            .add("text", input)
            .build()
        val request = Request.Builder()
            .url(url)
            .post(formBody)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback("Ошибка: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    callback(response.body?.string() ?: "Нет ответа")
                } else {
                    callback("Ошибка сервера")
                }
            }
        })
    }

}