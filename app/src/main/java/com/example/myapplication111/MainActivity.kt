package com.example.myapplication111

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.android.volley.Request
import androidx.compose.ui.Alignment
import androidx.compose.material3.MaterialTheme
import org.json.JSONObject
import com.example.myapplication111.ui.theme.MyApplication111Theme


class MainActivity : ComponentActivity() {
    private val apiKey = "" // Pega tu API Key aquí

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplication111Theme {
                ChatScreen()
            }
        }
    }

    @Composable
    fun ChatScreen() {
        var userMessage by remember { mutableStateOf("") }
        var botResponse by remember { mutableStateOf("Aquí aparecerá la respuesta del bot") }
        val context = this

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            TextField(
                value = userMessage,
                onValueChange = { userMessage = it },
                label = { Text("Escribe tu mensaje") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (userMessage.isNotBlank()) {
                        val mensajes = listOf("user" to userMessage)
                        callChatGPTAPI(context, mensajes) { response ->
                            botResponse = response ?: "No se recibió respuesta"
                        }
                        userMessage = ""
                    }
                },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Enviar")
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(text = "Bot dice:", style = MaterialTheme.typography.titleMedium)
            Text(text = botResponse, style = MaterialTheme.typography.bodyMedium)
        }
    }

    private fun callChatGPTAPI(context: ComponentActivity, mensaje: List<Pair<String, String>>, onResult: (String?) -> Unit) {
        val url = "https://api.openai.com/v1/chat/completions"
        val queue = Volley.newRequestQueue(context)

        val jsonBody = JSONObject().apply {
            put("model", "gpt-3.5-turbo")
            put(
                "messages", listOf(
                    mapOf("role" to "user", "content" to mensaje)
                )
            )
        }

        val requestBody = jsonBody.toString()

        val stringRequest = object : StringRequest(
            Method.POST, url,
            { response ->
                try {
                    val jsonResponse = JSONObject(response)
                    val choices = jsonResponse.getJSONArray("choices")
                    if (choices.length() > 0) {
                        val messageObj = choices.getJSONObject(0).getJSONObject("message")
                        val botText = messageObj.getString("content")
                        onResult(botText.trim())
                    } else {
                        onResult("Sin respuesta")
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    onResult("Error parseando respuesta")
                }
            },
            { error ->
                error.printStackTrace()
                val statusCode = error.networkResponse?.statusCode
                val responseData = error.networkResponse?.data?.decodeToString()
                onResult("Error HTTP $statusCode\nRespuesta: $responseData")
            }
        ) {

            override fun getBodyContentType(): String = "application/json"

            override fun getBody(): ByteArray = requestBody.toByteArray(Charsets.UTF_8)

            override fun getHeaders(): MutableMap<String, String> {
                return mutableMapOf(
                    "Authorization" to "Bearer $apiKey",
                    "Content-Type" to "application/json"
                )
            }
        }

        queue.add(stringRequest)
    }
}
