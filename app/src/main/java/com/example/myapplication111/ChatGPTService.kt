import android.content.Context
import com.android.volley.toolbox.Volley
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.Request
import org.json.JSONObject
import org.json.JSONArray

class ChatGPTService(private val context: Context, private val apiKey: String) {

    fun enviarMensaje(mensajeUsuario: String, callback: (String?) -> Unit) {
        val url = "https://api.openai.com/v1/chat/completions"
        val cola = Volley.newRequestQueue(context)

        // Construir el cuerpo JSON correctamente
        val message = JSONObject().apply {
            put("role", "user")
            put("content", mensajeUsuario)
        }

        val mensajes = JSONArray().apply {
            put(message)
        }

        val cuerpo = JSONObject().apply {
            put("model", "gpt-3.5-turbo")
            put("messages", message)
        }

        val request = object : JsonObjectRequest(Method.POST, url, cuerpo,
            { response ->
                try {
                    val content = response.getJSONArray("choices")
                        .getJSONObject(0)
                        .getJSONObject("message")
                        .getString("content")
                    callback(content.trim())
                } catch (e: Exception) {
                    callback("Error al leer respuesta")
                }
            },
            { error ->
                val mensajeError = error.networkResponse?.data?.let {
                    String(it)
                } ?: error.toString()
                callback("Error HTTP ${error.networkResponse?.statusCode ?: "?"}:\n$mensajeError")
            }
        ) {
            override fun getHeaders(): MutableMap<String, String> {
                return mutableMapOf(
                    "Authorization" to "Bearer $apiKey"
                )
            }
        }

        cola.add(request)
    }
}
