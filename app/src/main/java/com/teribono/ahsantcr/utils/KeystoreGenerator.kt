package com.teribono.ahsantcr.utils

import android.util.Base64
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.math.BigInteger
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.SecureRandom
import java.security.Signature
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class GeneratedKeystore(
    val keystoreBytes: ByteArray,
    val keystoreBase64: String,
    val alias: String,
    val subjectDn: String
)

/**
 * Pure Kotlin/Java PKCS12 release keystore generator using a 2048-bit RSA keypair
 * and a DER-encoded self-signed X.509 v3 certificate (25 years validity).
 * Requires zero external native or BouncyCastle dependencies.
 */
object KeystoreGenerator {

    private val OID_SHA256_WITH_RSA = byteArrayOf(
        0x2A, 0x86.toByte(), 0x48, 0x86.toByte(), 0xF7.toByte(), 0x0D, 0x01, 0x01, 0x0B
    )
    private val OID_COUNTRY = byteArrayOf(0x55, 0x04, 0x06)
    private val OID_ORG = byteArrayOf(0x55, 0x04, 0x0A)
    private val OID_COMMON_NAME = byteArrayOf(0x55, 0x04, 0x03)
    private val OID_KEY_USAGE = byteArrayOf(0x55, 0x1D, 0x0F)

    fun generatePkcs12Keystore(
        alias: String,
        password: String,
        commonName: String = "Android Release",
        organization: String = "App",
        country: String = "US",
        validityYears: Int = 25
    ): GeneratedKeystore {
        val cleanAlias = alias.trim()
        require(cleanAlias.isNotBlank()) { "Key alias is required." }
        require(password.length >= 6) { "Password must be at least 6 characters." }

        val keyPairGen = KeyPairGenerator.getInstance("RSA")
        keyPairGen.initialize(2048, SecureRandom())
        val keyPair = keyPairGen.generateKeyPair()

        val notBefore = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            add(Calendar.DAY_OF_YEAR, -1)
        }.time
        val notAfter = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            time = notBefore
            add(Calendar.YEAR, validityYears)
        }.time

        val serialBytes = ByteArray(16)
        SecureRandom().nextBytes(serialBytes)
        serialBytes[0] = (serialBytes[0].toInt() and 0x7F).toByte()
        if (serialBytes.all { it == 0.toByte() }) {
            serialBytes[serialBytes.lastIndex] = 1
        }
        val serialNumber = BigInteger(1, serialBytes)

        val sigAlgId = derSequence(derOid(OID_SHA256_WITH_RSA) + derNull())
        val nameDer = derSequence(
            derRdn(OID_COUNTRY, derPrintableString(country)) +
                derRdn(OID_ORG, derUtf8String(organization)) +
                derRdn(OID_COMMON_NAME, derUtf8String(commonName))
        )
        val validityDer = derSequence(derTime(notBefore) + derTime(notAfter))
        val versionDer = derContextExplicit(0, derInteger(BigInteger.valueOf(2)))

        // KeyUsage extension: digitalSignature (bit 0) -> 0x80
        val keyUsageValue = derOctetString(derBitString(byteArrayOf(0x80.toByte()), unusedBits = 7))
        val keyUsageExt = derSequence(derOid(OID_KEY_USAGE) + derBoolean(true) + keyUsageValue)
        val extensionsDer = derContextExplicit(3, derSequence(keyUsageExt))

        val tbsCert = derSequence(
            versionDer +
                derInteger(serialNumber) +
                sigAlgId +
                nameDer +
                validityDer +
                nameDer +
                keyPair.public.encoded +
                extensionsDer
        )

        val signature = Signature.getInstance("SHA256withRSA").apply {
            initSign(keyPair.private)
            update(tbsCert)
        }.sign()

        val fullCertDer = derSequence(
            tbsCert +
                sigAlgId +
                derBitString(signature, unusedBits = 0)
        )

        val certFactory = CertificateFactory.getInstance("X.509")
        val certificate = certFactory.generateCertificate(ByteArrayInputStream(fullCertDer)) as X509Certificate

        val keyStore = KeyStore.getInstance("PKCS12")
        val passwordChars = password.toCharArray()
        keyStore.load(null, passwordChars)
        keyStore.setKeyEntry(cleanAlias, keyPair.private, passwordChars, arrayOf(certificate))

        val output = ByteArrayOutputStream()
        keyStore.store(output, passwordChars)
        val keystoreBytes = output.toByteArray()
        val keystoreBase64 = Base64.encodeToString(keystoreBytes, Base64.NO_WRAP)

        return GeneratedKeystore(
            keystoreBytes = keystoreBytes,
            keystoreBase64 = keystoreBase64,
            alias = cleanAlias,
            subjectDn = "CN=$commonName, O=$organization, C=$country"
        )
    }

    private fun derRdn(oid: ByteArray, value: ByteArray): ByteArray =
        derSet(derSequence(derOid(oid) + value))

    private fun derTime(date: Date): ByteArray {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { time = date }
        val year = cal.get(Calendar.YEAR)
        return if (year in 1950..2049) {
            val fmt = SimpleDateFormat("yyMMddHHmmss'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            derTlv(0x17, fmt.format(date).toByteArray(Charsets.US_ASCII))
        } else {
            val fmt = SimpleDateFormat("yyyyMMddHHmmss'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            derTlv(0x18, fmt.format(date).toByteArray(Charsets.US_ASCII))
        }
    }

    private fun derSequence(content: ByteArray): ByteArray = derTlv(0x30, content)
    private fun derSet(content: ByteArray): ByteArray = derTlv(0x31, content)
    private fun derOid(oidBytes: ByteArray): ByteArray = derTlv(0x06, oidBytes)
    private fun derOctetString(bytes: ByteArray): ByteArray = derTlv(0x04, bytes)
    private fun derUtf8String(text: String): ByteArray = derTlv(0x0C, text.toByteArray(Charsets.UTF_8))
    private fun derPrintableString(text: String): ByteArray = derTlv(0x13, text.toByteArray(Charsets.US_ASCII))
    private fun derBoolean(value: Boolean): ByteArray = derTlv(0x01, byteArrayOf(if (value) 0xFF.toByte() else 0x00))
    private fun derNull(): ByteArray = byteArrayOf(0x05, 0x00)
    private fun derInteger(value: BigInteger): ByteArray = derTlv(0x02, value.toByteArray())
    private fun derBitString(bytes: ByteArray, unusedBits: Int): ByteArray =
        derTlv(0x03, byteArrayOf(unusedBits.toByte()) + bytes)
    private fun derContextExplicit(tagNumber: Int, content: ByteArray): ByteArray =
        derTlv(0xA0 or tagNumber, content)

    private fun derTlv(tag: Int, content: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(tag)
        writeDerLength(out, content.size)
        out.write(content)
        return out.toByteArray()
    }

    private fun writeDerLength(out: ByteArrayOutputStream, length: Int) {
        if (length < 128) {
            out.write(length)
        } else {
            val lenBytes = mutableListOf<Byte>()
            var value = length
            while (value > 0) {
                lenBytes.add(0, (value and 0xFF).toByte())
                value = value ushr 8
            }
            out.write(0x80 or lenBytes.size)
            for (b in lenBytes) {
                out.write(b.toInt() and 0xFF)
            }
        }
    }
}
