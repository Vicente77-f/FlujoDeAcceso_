package com.example.flujodeacceso_.model

data class FilaAcceso(val acceso: Acceso, val am: Int, val pm: Int) {
    val total: Int
        get() = am + pm
}

data class TurnoDelDia(val turno: Turno, val responsable: String, val totalIngresos: Int)

data class PanelSupervisorUiState(
    val cargando: Boolean = true,
    val esDemo: Boolean = true,
    val totalAm: Int = 0,
    val totalPm: Int = 0,
    val transito: Int = 0,
    val composicion: Map<CategoriaConteo, Int> = emptyMap(),
    val filas: List<FilaAcceso> = emptyList(),
    val turnos: List<TurnoDelDia> = emptyList(),
    val transacciones: Int? = null,
    val transaccionesPor100: String = "",
    val turnoPorEliminar: Turno? = null,
    val mensaje: String? = null
) {
    val totalIngresos: Int
        get() = totalAm + totalPm
}