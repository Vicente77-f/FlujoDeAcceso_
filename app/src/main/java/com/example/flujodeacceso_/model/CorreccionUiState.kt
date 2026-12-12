package com.example.flujodeacceso_.model

data class CorreccionUiState(
    val cargando: Boolean = true,
    val titulo: String = "",
    val horas: List<Int> = emptyList(),
    val horaSeleccionada: Int? = null,
    val valores: Map<CategoriaConteo, String> = emptyMap(),
    val guardando: Boolean = false,
    val mensaje: String? = null,
    val error: String? = null
)