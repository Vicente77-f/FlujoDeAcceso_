package com.example.flujodeacceso_.domain.seguridad

import java.security.MessageDigest

fun hashClave(clave: String): String =
    MessageDigest.getInstance("SHA-256")
        .digest(clave.toByteArray())
        .joinToString("") { "%02x".format(it) }