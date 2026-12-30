// Molok test build (2026-12-29): signature for the Molok SMS ingest endpoint (/api/deposit/ingest).
// Must match src/mk_deposits.mjs (smsCanon + hmac) in the Molok repository exactly:
//   canonical = JSON.stringify([src, body, recvAt, ts])   (all four values are strings)
//   sig       = hex( HMAC-SHA256(key = ingest key, message = canonical) )   lowercase
//   ts        = unix time in SECONDS (the server accepts +/- 600 s)
//   recvAt    = receive time in MILLISECONDS, as a decimal string
package cn.ppps.forwarder.utils.sender

import java.nio.charset.StandardCharsets
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

object MolokSign {

    class Fields(val ts: String, val recv: String, val sig: String)

    // Same result as JavaScript JSON.stringify applied to one string (well-formed JSON.stringify, ES2019):
    // quotes, backslash and control characters are escaped; lone UTF-16 surrogates are escaped; everything else is kept as is.
    fun jsonString(s: String): String {
        val sb = StringBuilder(s.length + 2)
        sb.append('"')
        var i = 0
        while (i < s.length) {
            val c = s[i]
            when {
                c == '"' -> sb.append("\\\"")
                c == '\\' -> sb.append("\\\\")
                c == '\b' -> sb.append("\\b")
                c == '\u000C' -> sb.append("\\f")
                c == '\n' -> sb.append("\\n")
                c == '\r' -> sb.append("\\r")
                c == '\t' -> sb.append("\\t")
                c < ' ' -> sb.append(unicodeEscape(c))
                Character.isHighSurrogate(c) -> {
                    if (i + 1 < s.length && Character.isLowSurrogate(s[i + 1])) {
                        sb.append(c).append(s[i + 1])
                        i++
                    } else {
                        sb.append(unicodeEscape(c))
                    }
                }
                Character.isLowSurrogate(c) -> sb.append(unicodeEscape(c))
                else -> sb.append(c)
            }
            i++
        }
        sb.append('"')
        return sb.toString()
    }

    private fun unicodeEscape(c: Char): String {
        val hex = Integer.toHexString(c.code)
        return "\\u" + "0000".substring(hex.length) + hex
    }

    fun canonical(src: String, body: String, recvAt: String, ts: String): String =
        "[" + jsonString(src) + "," + jsonString(body) + "," + jsonString(recvAt) + "," + jsonString(ts) + "]"

    fun hmacHex(key: String, message: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(key.toByteArray(StandardCharsets.UTF_8), "HmacSHA256"))
        val out = mac.doFinal(message.toByteArray(StandardCharsets.UTF_8))
        val sb = StringBuilder(out.size * 2)
        for (b in out) {
            val v = b.toInt() and 0xff
            if (v < 16) sb.append('0')
            sb.append(Integer.toHexString(v))
        }
        return sb.toString()
    }

    // Builds the three values that are sent with a message. tsSec = now in seconds, recvMs = receive time in milliseconds.
    fun sign(key: String, src: String, body: String, recvMs: Long, tsSec: Long): Fields {
        val ts = tsSec.toString()
        val recv = recvMs.toString()
        return Fields(ts, recv, hmacHex(key, canonical(src, body, recv, ts)))
    }
}
