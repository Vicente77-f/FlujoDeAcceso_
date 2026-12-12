package com.example.flujodeacceso_.model

data class ContadorUiState(
    val cargando: Boolean = true,
    val titulo: String = "",
    val subtitulo: String = "",
    val franjaActual: Int = 0,
    val fueraDeHorario: Boolean = false,
    val totales: Map<CategoriaConteo, Int> = emptyMap(),
    val restables: Set<CategoriaConteo> = emptySet(),
    val mensaje: String? = null,
    val error: String? = null,
    val puedeDeshacer: Boolean = false,
    val turnoFinalizado: Boolean = false
) {
    fun valor(categoria: CategoriaConteo): Int = totales[categoria] ?: 0

    val totalIngresos: Int
        get() = valor(CategoriaConteo.HOMBRE) + valor(CategoriaConteo.MUJER) +
                valor(CategoriaConteo.MENOR) + valor(CategoriaConteo.SIN_CLASIFICAR)
}