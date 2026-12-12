package com.example.flujodeacceso_.data.local.turno

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.flujodeacceso_.model.Acceso
import com.example.flujodeacceso_.model.TipoTurno
import com.example.flujodeacceso_.model.Turno

@Entity(tableName = "turnos")
data class TurnoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val usuarioId: Long,
    val acceso: Acceso,
    val tipo: TipoTurno,
    val fecha: String,
    val horaInicioReal: String,
    val horaFinReal: String?,
    val fotoUri: String,
    val exportado: Boolean = false,
    val idRemoto: Long? = null,
    val sincronizado: Boolean = false,
    val corregido: Boolean = false
)

fun TurnoEntity.aModelo(): Turno = Turno(
    id = id, usuarioId = usuarioId, acceso = acceso, tipo = tipo, fecha = fecha,
    horaInicioReal = horaInicioReal, horaFinReal = horaFinReal,
    fotoUri = fotoUri, exportado = exportado, corregido = corregido
)

fun Turno.aEntidad(): TurnoEntity = TurnoEntity(
    id = id, usuarioId = usuarioId, acceso = acceso, tipo = tipo, fecha = fecha,
    horaInicioReal = horaInicioReal, horaFinReal = horaFinReal,
    fotoUri = fotoUri, exportado = exportado, corregido = corregido
)