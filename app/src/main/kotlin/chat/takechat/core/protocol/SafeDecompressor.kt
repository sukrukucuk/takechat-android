package chat.takechat.core.protocol

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPInputStream

/**
 * C2 DÜZELTMESİ: Akışlı çözme, sabit üst sınır (64 KiB).
 * Gelen verideki `originalSize` başlığına güvenilmez.
 * Pre-auth bellek tükenmesi (OOM) engellenir.
 */
object SafeDecompressor {
    const val MAX_DECOMPRESSED = 64 * 1024

    fun gunzip(data: ByteArray): ByteArray {
        require(data.isNotEmpty()) { "boş sıkıştırılmış yük" }
        GZIPInputStream(ByteArrayInputStream(data)).use { gz ->
            val out = ByteArrayOutputStream()
            val buf = ByteArray(8 * 1024)
            var total = 0
            while (true) {
                val n = gz.read(buf)
                if (n < 0) break
                total += n
                if (total > MAX_DECOMPRESSED) {
                    throw DecompressionLimitExceeded(total, MAX_DECOMPRESSED)
                }
                out.write(buf, 0, n)
            }
            return out.toByteArray()
        }
    }
}

class DecompressionLimitExceeded(val attempted: Int, val limit: Int) :
    IllegalArgumentException("açılmış yük $attempted bayt, sınır $limit")
