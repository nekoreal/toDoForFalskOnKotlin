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
        val server= ServerApi()

        server.post(
            route = "register_user",
            params = mapOf("username" to "Nako12","password" to "Neko12" )
        ) { result ->
            runOnUiThread {
                textV.text = result
            }
        }
    }

    class ServerApi {
        private val client = OkHttpClient()
        private val url= "http://192.168.0.10:5000/"

        fun post(
            route: String,
            params: Map<String, String>,
            callback: (String) -> Unit
        ) {
            val curl=this.url+route
            val formBodyBuilder = FormBody.Builder()
            for ((key, value) in params) {
                formBodyBuilder.add(key, value)
            }
            val formBody = formBodyBuilder.build()

            val request = Request.Builder()
                .url(curl)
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

        fun get(
            url: String,
            callback: (String) -> Unit
        ) {
            val request = Request.Builder()
                .url(url)
                .get()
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