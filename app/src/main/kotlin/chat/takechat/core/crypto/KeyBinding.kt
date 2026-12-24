package chat.takechat.core.crypto

/**
 * H2 DÜZELTMESİ: Ed25519 imzalama anahtarının Noise statik
 * anahtarına kriptografik olarak bağlanması.
 */
class KeyBinding(
    private val ed25519Verifier: Ed25519Verifier,
) {
    data class Binding(
        val noiseStaticPub: ByteArray,
        val ed25519Pub: ByteArray,
        val signature: ByteArray,
    )

    fun verify(binding: Binding): Boolean {
        require(binding.noiseStaticPub.size == 32) { "noiseStaticPub 32 bayt olmalı" }
        require(binding.ed25519Pub.size == 32) { "ed25519Pub 32 bayt olmalı" }
        require(binding.signature.size == 64) { "signature 64 bayt olmalı" }
        val context = "takechat/v1/binding".toByteArray(Charsets.UTF_8) + binding.noiseStaticPub
        return ed25519Verifier.verify(binding.ed25519Pub, context, binding.signature)
    }
}

interface Ed25519Verifier {
    fun verify(publicKey: ByteArray, message: ByteArray, signature: ByteArray): Boolean
}
