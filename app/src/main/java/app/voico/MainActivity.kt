package app.voico

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Bundle
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

class MainActivity : Activity() {
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var recording: File? = null
    private lateinit var status: TextView
    private lateinit var endpoint: EditText
    private val http = OkHttpClient.Builder().callTimeout(20, TimeUnit.SECONDS).build()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24, 28, 24, 24) }
        root.addView(TextView(this).apply { text = "VOICO / Voice Studio"; textSize = 25f })
        root.addView(TextView(this).apply { text = "ضبط و مدیریت نمونه صدای خودت؛ پردازش سنگین روی سرور." })
        endpoint = EditText(this).apply { hint = "آدرس سرور HTTPS"; setSingleLine(true) }
        root.addView(endpoint)
        status = TextView(this).apply { text = "آماده ضبط"; textSize = 16f }
        root.addView(status)
        root.addView(Button(this).apply { text = "شروع ضبط"; setOnClickListener { startRecording() } })
        root.addView(Button(this).apply { text = "توقف ضبط"; setOnClickListener { stopRecording() } })
        root.addView(Button(this).apply { text = "پخش نمونه"; setOnClickListener { playRecording() } })
        root.addView(Button(this).apply { text = "بررسی اتصال سرور"; setOnClickListener { checkServer() } })
        root.addView(TextView(this).apply {
            text = "نسخه اولیه: ضبط و پخش محلی فعال است. پردازش گفتار و آواز تا نصب و آزمون مدل معتبر روی سرور غیرفعال می‌ماند."
            textSize = 13f
        })
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun startRecording() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 7); return
        }
        try {
            recording = File(getExternalFilesDir(null), "voico-sample.m4a")
            recorder?.release()
            recorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(192000)
                setAudioSamplingRate(48000)
                setOutputFile(recording!!.absolutePath)
                prepare(); start()
            }
            status.text = "در حال ضبط…"
        } catch (e: Exception) { status.text = "خطای ضبط: ${e.localizedMessage}" }
    }

    private fun stopRecording() {
        try { recorder?.stop(); status.text = "نمونه ذخیره شد." }
        catch (_: Exception) { status.text = "ضبط کامل نشد؛ دوباره تلاش کن." }
        finally { recorder?.release(); recorder = null }
    }

    private fun playRecording() {
        val file = recording
        if (file == null || !file.exists()) { status.text = "ابتدا نمونه ضبط کن."; return }
        try {
            player?.release()
            player = MediaPlayer().apply { setDataSource(file.absolutePath); prepare(); start(); setOnCompletionListener { it.release(); player = null } }
            status.text = "در حال پخش نمونه"
        } catch (e: Exception) { status.text = "خطای پخش: ${e.localizedMessage}" }
    }

    private fun checkServer() {
        val base = endpoint.text.toString().trim().trimEnd('/')
        if (!base.startsWith("https://")) { status.text = "آدرس سرور باید HTTPS باشد."; return }
        status.text = "در حال بررسی…"
        Thread {
            val result = try {
                http.newCall(Request.Builder().url("$base/health").get().build()).execute().use { "${it.code}: ${it.body?.string()?.take(300)}" }
            } catch (e: Exception) { "اتصال ناموفق: ${e.localizedMessage}" }
            runOnUiThread { status.text = result }
        }.start()
    }

    override fun onDestroy() {
        try { recorder?.release(); player?.release() } catch (_: Exception) {}
        super.onDestroy()
    }
}
