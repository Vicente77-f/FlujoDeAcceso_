package com.example.flujodeacceso_.domain

import com.example.flujodeacceso_.model.ConteoAcceso
import com.example.flujodeacceso_.model.Turno

const val ENCABEZADO_CSV = "fecha,turno,acceso,hora,hombres,mujeres,menores,sin_clasificar,transito"

fun generarCsv(turno: Turno, conteos: List<ConteoAcceso>): String = buildString {
    appendLine(ENCABEZADO_CSV)
    conteos
        .filter { it.totalIngresos > 0 }
        .sortedBy { it.hora }
        .forEach { c ->
            appendLine(
                listOf(
                    turno.fecha, turno.tipo.name, turno.acceso.name, c.hora,
                    c.hombres, c.mujeres, c.menores, c.sinClasificar, c.transito
                ).joinToString(",")
            )
        }
}

fun nombreArchivoCsv(turno: Turno): String =
    "flujo_${turno.fecha}_${turno.tipo.name}_${turno.acceso.name}.csv"