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
import java.io.File

class MainActivity : Activity() {
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var recording: File? = null
    private lateinit var status: TextView
    private lateinit var endpoint: EditText
    private lateinit var consent: CheckBox
    private lateinit var mode: Spinner
    private val api = VoicoApi()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24, 28, 24, 24) }
        root.addView(TextView(this).apply { text = "VOICO / Voice Studio"; textSize = 25f })
        root.addView(TextView(this).apply { text = "ضبط نمونه صدا روی گوشی؛ پردازش مدل‌های سنگین روی سرور." })
        endpoint = EditText(this).apply { hint = "آدرس سرور HTTPS"; setSingleLine(true) }
        root.addView(endpoint)
        mode = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                listOf("speech", "singing"))
        }
        root.addView(TextView(this).apply { text = "نوع پردازش" })
        root.addView(mode)
        status = TextView(this).apply { text = "آماده ضبط"; textSize = 16f }
        root.addView(status)
        root.addView(Button(this).apply { text = "شروع ضبط"; setOnClickListener { startRecording() } })
        root.addView(Button(this).apply { text = "توقف ضبط"; setOnClickListener { stopRecording() } })
        root.addView(Button(this).apply { text = "پخش نمونه"; setOnClickListener { playRecording() } })
        consent = CheckBox(this).apply { text = "این صدا متعلق به خودم است یا اجازه روشن صاحب صدا را دارم." }
        root.addView(consent)
        root.addView(Button(this).apply { text = "بررسی قابلیت‌های سرور"; setOnClickListener { checkServer() } })
        root.addView(Button(this).apply { text = "ارسال نمونه برای پردازش"; setOnClickListener { uploadRecording() } })
        root.addView(TextView(this).apply {
            text = "تا زمانی که مدل معتبر روی سرور نصب و آزمایش نشده باشد، پردازش غیرفعال می‌ماند. این نسخه فقط ضبط، پخش و اتصال پایه را فراهم می‌کند."
            textSize = 13f
        })
        setContentView(ScrollView(this).apply { addView(root) })
    }

    private fun baseUrl(): String? {
        val base = endpoint.text.toString().trim().trimEnd('/')
        if (!base.startsWith("https://")) { status.text = "آدرس سرور باید HTTPS باشد."; return null }
        return base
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
        val base = baseUrl() ?: return
        status.text = "در حال بررسی قابلیت‌ها…"
        Thread {
            val result = try {
                val c = api.capabilities(base)
                "Speech: ${c.speech} | Singing: ${c.singing} | Models: ${c.models.joinToString()}"
            } catch (e: Exception) { "اتصال ناموفق: ${e.localizedMessage}" }
            runOnUiThread { status.text = result }
        }.start()
    }

    private fun uploadRecording() {
        val base = baseUrl() ?: return
        val file = recording
        if (file == null || !file.exists()) { status.text = "ابتدا نمونه ضبط کن."; return }
        if (!consent.isChecked) { status.text = "ابتدا تأیید مالکیت یا اجازه صدا را فعال کن."; return }
        val selectedMode = mode.selectedItem.toString()
        status.text = "در حال ارسال امن نمونه…"
        Thread {
            val result = try { api.submitAudio(base, file, selectedMode, true) }
            catch (e: Exception) { "ارسال/پردازش انجام نشد: ${e.localizedMessage}" }
            runOnUiThread { status.text = result }
        }.start()
    }

    override fun onDestroy() {
        try { recorder?.release(); player?.release() } catch (_: Exception) {}
        super.onDestroy()
    }
}
