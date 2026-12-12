package com.example.flujodeacceso_.model

data class IniciarTurnoUiState(
    val nombreUsuario: String = "",
    val tipo: TipoTurno? = null,
    val acceso: Acceso? = null,
    val fotoUri: String? = null,
    val horaFoto: String? = null,
    val errorTipo: String? = null,
    val errorAcceso: String? = null,
    val errorFoto: String? = null,
    val errorGeneral: String? = null,
    val guardando: Boolean = false,
    val turnoCreadoId: Long? = null,
    val clima: Clima? = null

)
