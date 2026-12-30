package app.voico

import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.File

class VoicoApiTest {
    @Test fun uploadRequiresPermissionConfirmation() {
        val api = VoicoApi()
        val temp = File.createTempFile("voico-test", ".m4a")
        try {
            temp.writeBytes(byteArrayOf(1, 2, 3))
            assertThrows(IllegalArgumentException::class.java) {
                api.submitAudio("https://example.invalid", temp, "speech", false)
            }
        } finally { temp.delete() }
    }
}
