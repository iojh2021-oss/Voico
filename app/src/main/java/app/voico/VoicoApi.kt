package app.voico

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

data class ServerCapabilities(val speech: Boolean, val singing: Boolean, val models: List<String>)

class VoicoApi {
    private val client = OkHttpClient.Builder().connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS).callTimeout(90, TimeUnit.SECONDS).build()

    fun health(baseUrl: String): String {
        val request = Request.Builder().url("$baseUrl/health").get().build()
        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("HTTP " + response.code)
            response.body?.string() ?: "{}"
        }
    }

    fun capabilities(baseUrl: String): ServerCapabilities {
        val request = Request.Builder().url("$baseUrl/v1/capabilities").get().build()
        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("HTTP " + response.code)
            val json = JSONObject(response.body?.string() ?: "{}")
            val models = json.optJSONArray("models")
            ServerCapabilities(json.optBoolean("speech_generation") || json.optBoolean("speech_conversion"),
                json.optBoolean("singing_conversion"),
                buildList { if (models != null) for (i in 0 until models.length()) add(models.optString(i)) })
        }
    }

    fun submitAudio(baseUrl: String, audio: File, mode: String, consent: Boolean): String {
        require(consent) { "Voice ownership/permission confirmation is required." }
        require(audio.exists() && audio.length() in 1..(40L * 1024 * 1024)) { "Audio file is missing or exceeds 40 MB." }
        val body = MultipartBody.Builder().setType(MultipartBody.FORM)
            .addFormDataPart("mode", mode)
            .addFormDataPart("voice_permission_confirmed", "true")
            .addFormDataPart("audio", audio.name, audio.asRequestBody("audio/mp4".toMediaType())).build()
        val request = Request.Builder().url("$baseUrl/v1/jobs").post(body).build()
        return client.newCall(request).execute().use { response ->
            val text = response.body?.string() ?: "{}"
            if (!response.isSuccessful) error("Server " + response.code + ": " + text)
            text
        }
    }
}
