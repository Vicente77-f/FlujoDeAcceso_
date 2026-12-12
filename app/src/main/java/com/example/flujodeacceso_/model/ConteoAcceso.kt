package com.example.flujodeacceso_.model

data class ConteoAcceso(
    val turnoId: Long,
    val acceso: Acceso,
    val fecha: String,
    val hora: Int,
    val hombres: Int = 0,
    val mujeres: Int = 0,
    val menores: Int = 0,
    val sinClasificar: Int = 0,
    val transito: Int = 0

){
    val totalIngresos: Int
        get() = hombres + mujeres + menores + sinClasificar

}
