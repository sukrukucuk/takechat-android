package chat.takechat.core.common

/**
 * C1 + H3 DÜZELTMESİ: Tek izin verilen log arayüzü.
 * Release'de ProGuard tüm çağrıları siler (ileri fazda eklenecek).
 * Debug'da bile hex anahtar içeren mesajlar reddedilir.
 */
object SecureLog {

    fun d(tag: String, message: () -> String) {
        if (!BuildFlags.isDebug) return
        android.util.Log.d(tag, message().also { ensureNoSensitivePayload(it) })
    }

    fun w(tag: String, message: () -> String) {
        if (!BuildFlags.isDebug) return
        android.util.Log.w(tag, message().also { ensureNoSensitivePayload(it) })
    }

    fun e(tag: String, t: Throwable? = null, message: () -> String) {
        if (!BuildFlags.isDebug) return
        android.util.Log.e(tag, message().also { ensureNoSensitivePayload(it) }, t)
    }

    private fun ensureNoSensitivePayload(msg: String) {
        if (HEX_KEY_REGEX.containsMatchIn(msg)) {
            throw IllegalStateException(
                "SecureLog: mesaj hex anahtar içeriyor gibi görünüyor — loglanamaz")
        }
    }

    private val HEX_KEY_REGEX = Regex("\\b[0-9a-fA-F]{32,}\\b")
}

object BuildFlags {
    val isDebug: Boolean = System.getProperty("takechat.build.debug", "true") == "true"
}
