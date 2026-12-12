package com.example.flujodeacceso_.model

data class Turno(
    val id: Long = 0L,
    val usuarioId: Long,
    val acceso: Acceso,
    val tipo: TipoTurno,
    val fecha: String,
    val horaInicioReal: String,
    val horaFinReal: String?,
    val fotoUri: String,
    val exportado: Boolean = false,
    val corregido: Boolean = false
) {
    val estaAbierto: Boolean
        get() = horaFinReal == null
}
