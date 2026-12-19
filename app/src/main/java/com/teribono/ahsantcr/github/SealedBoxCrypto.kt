package com.teribono.ahsantcr.github

import android.util.Base64
import com.goterl.lazysodium.LazySodium
import com.goterl.lazysodium.LazySodiumAndroid
import com.goterl.lazysodium.SodiumAndroid
import com.goterl.lazysodium.utils.Key
import java.security.SecureRandom

/**
 * Encrypts GitHub Actions repository secrets using verified Libsodium SealedBox
 * (`crypto_box_seal`) via lazysodium-android + JNA, encoded with Base64.NO_WRAP.
 */
object SealedBoxCrypto {

    private val lazySodium: LazySodiumAndroid by lazy {
        LazySodiumAndroid(SodiumAndroid())
    }

    fun sealToBase64(plaintext: String, recipientPublicKeyBase64: String): String {
        val recipientPk = Base64.decode(recipientPublicKeyBase64.trim(), Base64.DEFAULT)
        require(recipientPk.size == 32) { "Invalid recipient public key length (${recipientPk.size} bytes)." }
        val key = Key.fromBytes(recipientPk)
        val hexCipher = lazySodium.cryptoBoxSealEasy(plaintext, key)
        val cipherBytes = LazySodium.toBin(hexCipher)
        return Base64.encodeToString(cipherBytes, Base64.NO_WRAP)
    }

    fun seal(message: ByteArray, recipientPk: ByteArray): ByteArray {
        val ephemeralSk = ByteArray(32)
        SecureRandom().nextBytes(ephemeralSk)
        ephemeralSk[0] = (ephemeralSk[0].toInt() and 248).toByte()
        ephemeralSk[31] = ((ephemeralSk[31].toInt() and 127) or 64).toByte()

        val ephemeralPk = x25519Base(ephemeralSk)
        val nonce = blake2b24(ephemeralPk + recipientPk)
        val sharedSecret = x25519(ephemeralSk, recipientPk)
        val boxKey = hsalsa20ZeroNonce(sharedSecret)
        val ciphertext = secretBox(message, nonce, boxKey)

        return ephemeralPk + ciphertext
    }

    private fun secretBox(message: ByteArray, nonce: ByteArray, key: ByteArray): ByteArray {
        val subkey = hsalsa20(nonce.copyOfRange(0, 16), key)
        val streamNonce = nonce.copyOfRange(16, 24)

        val padded = ByteArray(32 + message.size)
        System.arraycopy(message, 0, padded, 32, message.size)

        val xored = salsa20Xor(padded, streamNonce, subkey)
        val polyKey = xored.copyOfRange(0, 32)
        val cipher = xored.copyOfRange(32, xored.size)
        val tag = poly1305(cipher, polyKey)

        return tag + cipher
    }

    private fun hsalsa20ZeroNonce(shared: ByteArray): ByteArray {
        val sigma = "expand 32-byte k".toByteArray(Charsets.US_ASCII)
        val state = IntArray(16)
        state[0] = load32Le(sigma, 0)
        state[1] = load32Le(shared, 0)
        state[2] = load32Le(shared, 4)
        state[3] = load32Le(shared, 8)
        state[4] = load32Le(shared, 12)
        state[5] = load32Le(sigma, 4)
        state[6] = 0
        state[7] = 0
        state[8] = 0
        state[9] = 0
        state[10] = load32Le(sigma, 8)
        state[11] = load32Le(shared, 16)
        state[12] = load32Le(shared, 20)
        state[13] = load32Le(shared, 24)
        state[14] = load32Le(shared, 28)
        state[15] = load32Le(sigma, 12)

        salsaCoreRounds(state)

        val out = ByteArray(32)
        store32Le(out, 0, state[0])
        store32Le(out, 4, state[5])
        store32Le(out, 8, state[10])
        store32Le(out, 12, state[15])
        store32Le(out, 16, state[6])
        store32Le(out, 20, state[7])
        store32Le(out, 24, state[8])
        store32Le(out, 28, state[9])
        return out
    }

    private fun hsalsa20(in16: ByteArray, key: ByteArray): ByteArray {
        val sigma = "expand 32-byte k".toByteArray(Charsets.US_ASCII)
        val state = IntArray(16)
        state[0] = load32Le(sigma, 0)
        state[1] = load32Le(key, 0)
        state[2] = load32Le(key, 4)
        state[3] = load32Le(key, 8)
        state[4] = load32Le(key, 12)
        state[5] = load32Le(sigma, 4)
        state[6] = load32Le(in16, 0)
        state[7] = load32Le(in16, 4)
        state[8] = load32Le(in16, 8)
        state[9] = load32Le(in16, 12)
        state[10] = load32Le(sigma, 8)
        state[11] = load32Le(key, 16)
        state[12] = load32Le(key, 20)
        state[13] = load32Le(key, 24)
        state[14] = load32Le(key, 28)
        state[15] = load32Le(sigma, 12)

        salsaCoreRounds(state)

        val out = ByteArray(32)
        store32Le(out, 0, state[0])
        store32Le(out, 4, state[5])
        store32Le(out, 8, state[10])
        store32Le(out, 12, state[15])
        store32Le(out, 16, state[6])
        store32Le(out, 20, state[7])
        store32Le(out, 24, state[8])
        store32Le(out, 28, state[9])
        return out
    }

    private fun salsa20Xor(input: ByteArray, nonce8: ByteArray, key: ByteArray): ByteArray {
        val sigma = "expand 32-byte k".toByteArray(Charsets.US_ASCII)
        val out = ByteArray(input.size)
        var counter = 0L
        var offset = 0
        val block = ByteArray(64)

        while (offset < input.size) {
            val state = IntArray(16)
            state[0] = load32Le(sigma, 0)
            state[1] = load32Le(key, 0)
            state[2] = load32Le(key, 4)
            state[3] = load32Le(key, 8)
            state[4] = load32Le(key, 12)
            state[5] = load32Le(sigma, 4)
            state[6] = load32Le(nonce8, 0)
            state[7] = load32Le(nonce8, 4)
            state[8] = (counter and 0xffffffffL).toInt()
            state[9] = ((counter ushr 32) and 0xffffffffL).toInt()
            state[10] = load32Le(sigma, 8)
            state[11] = load32Le(key, 16)
            state[12] = load32Le(key, 20)
            state[13] = load32Le(key, 24)
            state[14] = load32Le(key, 28)
            state[15] = load32Le(sigma, 12)

            val initial = state.clone()
            salsaCoreRounds(state)
            for (i in 0 until 16) {
                store32Le(block, i * 4, state[i] + initial[i])
            }

            val chunk = minOf(64, input.size - offset)
            for (i in 0 until chunk) {
                out[offset + i] = (input[offset + i].toInt() xor block[i].toInt()).toByte()
            }
            offset += chunk
            counter++
        }
        return out
    }

    private fun salsaCoreRounds(x: IntArray) {
        for (i in 0 until 10) {
            x[4] = x[4] xor rotl(x[0] + x[12], 7)
            x[8] = x[8] xor rotl(x[4] + x[0], 9)
            x[12] = x[12] xor rotl(x[8] + x[4], 13)
            x[0] = x[0] xor rotl(x[12] + x[8], 18)

            x[9] = x[9] xor rotl(x[5] + x[1], 7)
            x[13] = x[13] xor rotl(x[9] + x[5], 9)
            x[1] = x[1] xor rotl(x[13] + x[9], 13)
            x[5] = x[5] xor rotl(x[1] + x[13], 18)

            x[14] = x[14] xor rotl(x[10] + x[6], 7)
            x[2] = x[2] xor rotl(x[14] + x[10], 9)
            x[6] = x[6] xor rotl(x[2] + x[14], 13)
            x[10] = x[10] xor rotl(x[6] + x[2], 18)

            x[3] = x[3] xor rotl(x[15] + x[11], 7)
            x[7] = x[7] xor rotl(x[3] + x[15], 9)
            x[11] = x[11] xor rotl(x[7] + x[3], 13)
            x[15] = x[15] xor rotl(x[11] + x[7], 18)

            x[1] = x[1] xor rotl(x[0] + x[3], 7)
            x[2] = x[2] xor rotl(x[1] + x[0], 9)
            x[3] = x[3] xor rotl(x[2] + x[1], 13)
            x[0] = x[0] xor rotl(x[3] + x[2], 18)

            x[6] = x[6] xor rotl(x[5] + x[4], 7)
            x[7] = x[7] xor rotl(x[6] + x[5], 9)
            x[4] = x[4] xor rotl(x[7] + x[6], 13)
            x[5] = x[5] xor rotl(x[4] + x[7], 18)

            x[11] = x[11] xor rotl(x[10] + x[9], 7)
            x[8] = x[8] xor rotl(x[11] + x[10], 9)
            x[9] = x[9] xor rotl(x[8] + x[11], 13)
            x[10] = x[10] xor rotl(x[9] + x[8], 18)

            x[12] = x[12] xor rotl(x[15] + x[14], 7)
            x[13] = x[13] xor rotl(x[12] + x[15], 9)
            x[14] = x[14] xor rotl(x[13] + x[12], 13)
            x[15] = x[15] xor rotl(x[14] + x[13], 18)
        }
    }

    private fun poly1305(msg: ByteArray, key: ByteArray): ByteArray {
        val rBytes = key.copyOfRange(0, 16)
        rBytes[3] = (rBytes[3].toInt() and 15).toByte()
        rBytes[7] = (rBytes[7].toInt() and 15).toByte()
        rBytes[11] = (rBytes[11].toInt() and 15).toByte()
        rBytes[15] = (rBytes[15].toInt() and 15).toByte()
        rBytes[4] = (rBytes[4].toInt() and 252).toByte()
        rBytes[8] = (rBytes[8].toInt() and 252).toByte()
        rBytes[12] = (rBytes[12].toInt() and 252).toByte()

        val rBig = java.math.BigInteger(1, rBytes.reversedArray())
        val sBig = java.math.BigInteger(1, key.copyOfRange(16, 32).reversedArray())
        val p = java.math.BigInteger.ONE.shiftLeft(130).subtract(java.math.BigInteger.valueOf(5))

        var acc = java.math.BigInteger.ZERO
        var offset = 0
        while (offset < msg.size) {
            val chunkLen = minOf(16, msg.size - offset)
            val block = ByteArray(chunkLen + 1)
            System.arraycopy(msg, offset, block, 0, chunkLen)
            block[chunkLen] = 1
            val n = java.math.BigInteger(1, block.reversedArray())
            acc = acc.add(n).multiply(rBig).mod(p)
            offset += chunkLen
        }
        val tagVal = acc.add(sBig)
        val tagLe = tagVal.toByteArray().reversedArray()
        val out = ByteArray(16)
        for (i in 0 until minOf(16, tagLe.size)) {
            out[i] = tagLe[i]
        }
        return out
    }

    private fun x25519Base(scalar: ByteArray): ByteArray {
        val base = ByteArray(32)
        base[0] = 9
        return x25519(scalar, base)
    }

    private fun x25519(k: ByteArray, uBytes: ByteArray): ByteArray {
        val p = java.math.BigInteger.ONE.shiftLeft(255).subtract(java.math.BigInteger.valueOf(19))
        val a24 = java.math.BigInteger.valueOf(121665)

        val clamped = k.clone()
        clamped[0] = (clamped[0].toInt() and 248).toByte()
        clamped[31] = (clamped[31].toInt() and 127).toByte()
        clamped[31] = (clamped[31].toInt() or 64).toByte()

        val uMasked = uBytes.clone()
        uMasked[31] = (uMasked[31].toInt() and 127).toByte()
        val x1 = java.math.BigInteger(1, uMasked.reversedArray()).mod(p)

        var x2 = java.math.BigInteger.ONE
        var z2 = java.math.BigInteger.ZERO
        var x3 = x1
        var z3 = java.math.BigInteger.ONE
        var swap = 0

        for (t in 254 downTo 0) {
            val kt = ((clamped[t / 8].toInt() ushr (t % 8)) and 1)
            swap = swap xor kt
            if (swap != 0) {
                val tx = x2; x2 = x3; x3 = tx
                val tz = z2; z2 = z3; z3 = tz
            }
            swap = kt

            val a = x2.add(z2).mod(p)
            val aa = a.multiply(a).mod(p)
            val b = x2.subtract(z2).mod(p)
            val bb = b.multiply(b).mod(p)
            val e = aa.subtract(bb).mod(p)
            val c = x3.add(z3).mod(p)
            val d = x3.subtract(z3).mod(p)
            val da = d.multiply(a).mod(p)
            val cb = c.multiply(b).mod(p)

            x3 = da.add(cb).modPow(java.math.BigInteger.TWO, p)
            z3 = x1.multiply(da.subtract(cb).modPow(java.math.BigInteger.TWO, p)).mod(p)
            x2 = aa.multiply(bb).mod(p)
            z2 = e.multiply(aa.add(a24.multiply(e)).mod(p)).mod(p)
        }
        if (swap != 0) {
            val tx = x2; x2 = x3; x3 = tx
            val tz = z2; z2 = z3; z3 = tz
        }
        val res = x2.multiply(z2.modInverse(p)).mod(p)
        val le = res.toByteArray().reversedArray()
        val out = ByteArray(32)
        for (i in 0 until minOf(32, le.size)) {
            out[i] = le[i]
        }
        return out
    }

    private fun blake2b24(input: ByteArray): ByteArray {
        val iv = longArrayOf(
            0x6a09e667f3bcc908L, -0x4498517a7b3558c5L, 0x3c6ef372fe94f82bL, -0x5ab00ac5a0e2c90fL,
            0x510e527fade682d1L, -0x64fa9773d4c193e1L, 0x1f83d9abfb41bd6bL, 0x5be0cd19137e2179L
        )
        val sigma = arrayOf(
            intArrayOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15),
            intArrayOf(14, 10, 4, 8, 9, 15, 13, 6, 1, 12, 0, 2, 11, 7, 5, 3),
            intArrayOf(11, 8, 12, 0, 5, 2, 15, 13, 10, 14, 3, 6, 7, 1, 9, 4),
            intArrayOf(7, 9, 3, 1, 13, 12, 11, 14, 2, 6, 5, 10, 4, 0, 15, 8),
            intArrayOf(9, 0, 5, 7, 2, 4, 10, 15, 14, 1, 11, 12, 6, 8, 3, 13),
            intArrayOf(2, 12, 6, 10, 0, 11, 8, 3, 4, 13, 7, 5, 15, 14, 1, 9),
            intArrayOf(12, 5, 1, 15, 14, 13, 4, 10, 0, 7, 6, 3, 9, 2, 8, 11),
            intArrayOf(13, 11, 7, 14, 12, 1, 3, 9, 5, 0, 15, 4, 8, 6, 2, 10),
            intArrayOf(6, 15, 14, 9, 11, 3, 0, 8, 12, 2, 13, 7, 1, 4, 10, 5),
            intArrayOf(10, 2, 8, 4, 7, 6, 1, 5, 15, 11, 9, 14, 3, 12, 13, 0),
            intArrayOf(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15),
            intArrayOf(14, 10, 4, 8, 9, 15, 13, 6, 1, 12, 0, 2, 11, 7, 5, 3)
        )

        val h = iv.clone()
        h[0] = h[0] xor 0x01010018L

        val block = ByteArray(128)
        System.arraycopy(input, 0, block, 0, minOf(input.size, 128))
        val m = LongArray(16) { i -> load64Le(block, i * 8) }

        val v = LongArray(16)
        for (i in 0 until 8) {
            v[i] = h[i]
            v[i + 8] = iv[i]
        }
        v[12] = v[12] xor input.size.toLong()
        v[14] = v[14] xor -1L

        fun g(a: Int, b: Int, c: Int, d: Int, x: Long, y: Long) {
            v[a] = v[a] + v[b] + x
            v[d] = java.lang.Long.rotateRight(v[d] xor v[a], 32)
            v[c] = v[c] + v[d]
            v[b] = java.lang.Long.rotateRight(v[b] xor v[c], 24)
            v[a] = v[a] + v[b] + y
            v[d] = java.lang.Long.rotateRight(v[d] xor v[a], 16)
            v[c] = v[c] + v[d]
            v[b] = java.lang.Long.rotateRight(v[b] xor v[c], 63)
        }

        for (r in 0 until 12) {
            val s = sigma[r]
            g(0, 4, 8, 12, m[s[0]], m[s[1]])
            g(1, 5, 9, 13, m[s[2]], m[s[3]])
            g(2, 6, 10, 14, m[s[4]], m[s[5]])
            g(3, 7, 11, 15, m[s[6]], m[s[7]])
            g(0, 5, 10, 15, m[s[8]], m[s[9]])
            g(1, 6, 11, 12, m[s[10]], m[s[11]])
            g(2, 7, 8, 13, m[s[12]], m[s[13]])
            g(3, 4, 9, 14, m[s[14]], m[s[15]])
        }

        for (i in 0 until 8) {
            h[i] = h[i] xor v[i] xor v[i + 8]
        }

        val out = ByteArray(24)
        for (i in 0 until 3) {
            store64Le(out, i * 8, h[i])
        }
        return out
    }

    private fun rotl(x: Int, n: Int): Int = (x shl n) or (x ushr (32 - n))

    private fun load32Le(b: ByteArray, off: Int): Int =
        (b[off].toInt() and 0xff) or
            ((b[off + 1].toInt() and 0xff) shl 8) or
            ((b[off + 2].toInt() and 0xff) shl 16) or
            ((b[off + 3].toInt() and 0xff) shl 24)

    private fun store32Le(b: ByteArray, off: Int, v: Int) {
        b[off] = (v and 0xff).toByte()
        b[off + 1] = ((v ushr 8) and 0xff).toByte()
        b[off + 2] = ((v ushr 16) and 0xff).toByte()
        b[off + 3] = ((v ushr 24) and 0xff).toByte()
    }

    private fun load64Le(b: ByteArray, off: Int): Long {
        var r = 0L
        for (i in 0 until 8) {
            r = r or ((b[off + i].toLong() and 0xffL) shl (8 * i))
        }
        return r
    }

    private fun store64Le(b: ByteArray, off: Int, v: Long) {
        for (i in 0 until 8) {
            b[off + i] = ((v ushr (8 * i)) and 0xffL).toByte()
        }
    }
}
