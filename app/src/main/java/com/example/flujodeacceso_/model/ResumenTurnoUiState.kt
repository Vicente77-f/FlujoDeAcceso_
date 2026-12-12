package com.example.flujodeacceso_.model

data class ResumenTurnoUiState(
    val cargando: Boolean = true,
    val titulo: String = "",
    val subtitulo: String = "",
    val responsable: String = "",
    val horario: String = "",
    val fotoUri: String? = null,
    val totales: Map<CategoriaConteo, Int> = emptyMap(),
    val porHora: List<ConteoAcceso> = emptyList(),
    val vistaPreviaCsv: String = "",
    val nombreArchivo: String = "",
    val exportado: Boolean = false,
    val corregido: Boolean = false,
    val exportando: Boolean = false,
    val mensaje: String? = null,
    val error: String? = null
) {
    fun valor(categoria: CategoriaConteo): Int = totales[categoria] ?: 0

    val totalIngresos: Int
        get() = valor(CategoriaConteo.HOMBRE) + valor(CategoriaConteo.MUJER) +
                valor(CategoriaConteo.MENOR) + valor(CategoriaConteo.SIN_CLASIFICAR)
}