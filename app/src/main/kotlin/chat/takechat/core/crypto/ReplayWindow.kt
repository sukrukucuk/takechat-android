package chat.takechat.core.crypto

/**
 * H1 DÜZELTMESİ: Sliding-window tekrar oynatma koruması.
 * Bit kaydırma yönü doğrudur.
 */
class ReplayWindow(private val window: Int = 64) {
    init { require(window in 1..63) }

    private var initialized = false
    private var highest = 0L
    private var bitmap = 0L

    @Synchronized
    fun checkAndRecord(seq: Long): Boolean {
        if (seq < 0) return false

        if (!initialized) {
            initialized = true
            highest = seq
            bitmap = 1L
            return true
        }

        if (seq > highest) {
            val shift = seq - highest
            bitmap = if (shift >= window) 1L else (bitmap shl shift.toInt()) or 1L
            highest = seq
            return true
        }

        val offset = (highest - seq).toInt()
        if (offset >= window) return false

        val mask = 1L shl offset
        if (bitmap and mask != 0L) return false

        bitmap = bitmap or mask
        return true
    }

    @Synchronized
    fun reset() {
        initialized = false
        highest = 0L
        bitmap = 0L
    }
}
