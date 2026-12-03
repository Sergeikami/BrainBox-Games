package com.example.brainbox.network

import java.security.MessageDigest

/**
 * Convierte un texto plano en su representación Hash SHA-256 en minúsculas (64 caracteres hexadecimales).
 */
fun String.toSha256(): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest(this.toByteArray(Charsets.UTF_8))
    return bytes.joinToString("") { "%02x".format(it) }
}
