package com.datec.egx.staff.feature.scanner.domain.util

import android.util.Base64
import org.json.JSONObject

object QRPayloadParser {

    fun extractIdn(from: String): String? = parseJson(from)
        ?.optString("identityId")?.takeIf { it.isNotEmpty() }
        ?: from.trim().takeIf { it.startsWith("idn_") }

    fun extractExp(from: String): String? = parseJson(from)
        ?.optString("exp")?.takeIf { it.isNotEmpty() }

    private fun parseJson(from: String): JSONObject? {
        val trimmed = from.trim()
        if (trimmed.isEmpty()) return null

        // PASETO: version.purpose.payload.footer?
        val parts = trimmed.split(".")
        if (parts.size < 3) return null

        val decoded = base64urlDecode(parts[2]) ?: return null
        val jsonBytes = firstJsonObject(decoded) ?: return null

        return try {
            JSONObject(String(jsonBytes))
        } catch (e: Exception) {
            null
        }
    }

    private fun base64urlDecode(s: String): ByteArray? {
        var str = s.replace("-", "+").replace("_", "/")
        val pad = str.length % 4
        if (pad != 0) str += "=".repeat(4 - pad)
        return try {
            Base64.decode(str, Base64.DEFAULT)
        } catch (e: Exception) {
            null
        }
    }

    private fun firstJsonObject(data: ByteArray): ByteArray? {
        val start = data.indexOfFirst { it == 0x7B.toByte() }
        if (start < 0) return null

        var depth = 0
        var inString = false
        var escaped = false
        var i = start

        while (i < data.size) {
            val b = data[i]
            if (inString) {
                when {
                    escaped -> escaped = false
                    b == 0x5C.toByte() -> escaped = true
                    b == 0x22.toByte() -> inString = false
                }
            } else {
                when (b) {
                    0x22.toByte() -> inString = true
                    0x7B.toByte() -> depth++
                    0x7D.toByte() -> {
                        depth--
                        if (depth == 0) return data.copyOfRange(start, i + 1)
                    }
                }
            }
            i++
        }
        return null
    }
}
