package com.example.flujodeacceso_.data.local.turno

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TurnoDao {

    @Insert
    suspend fun insertarTurno(turno: TurnoEntity): Long

    @Update
    suspend fun actualizarTurno(turno: TurnoEntity)

    @Delete
    suspend fun eliminarTurno(turno: TurnoEntity)

    @Query("SELECT * FROM turnos WHERE id = :id")
    suspend fun buscarTurno(id: Long): TurnoEntity?

    @Query("UPDATE turnos SET horaFinReal = :horaFin, sincronizado = 0 WHERE id = :id")
    suspend fun cerrarTurno(id: Long, horaFin: String)

    @Query("SELECT * FROM turnos WHERE usuarioId = :usuarioId AND horaFinReal IS NULL ORDER BY id DESC LIMIT 1")
    suspend fun turnoAbiertoDe(usuarioId: Long): TurnoEntity?

    @Query("SELECT * FROM turnos WHERE fecha = :fecha ORDER BY tipo, acceso")
    fun turnosDeFecha(fecha: String): Flow<List<TurnoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarConteo(conteo: ConteoAccesoEntity)

    @Update
    suspend fun actualizarConteo(conteo: ConteoAccesoEntity)

    @Query("SELECT * FROM conteos WHERE turnoId = :turnoId ORDER BY hora")
    suspend fun conteosDeTurno(turnoId: Long): List<ConteoAccesoEntity>

    @Query("SELECT * FROM conteos WHERE fecha = :fecha")
    fun conteosDeFecha(fecha: String): Flow<List<ConteoAccesoEntity>>

    @Query("SELECT * FROM turnos WHERE idRemoto IS NULL")
    suspend fun turnosSinIdRemoto(): List<TurnoEntity>

    @Query("UPDATE turnos SET idRemoto = :idRemoto WHERE id = :id")
    suspend fun asignarIdRemoto(id: Long, idRemoto: Long)

    @Query("SELECT * FROM turnos WHERE idRemoto IS NOT NULL AND sincronizado = 0")
    suspend fun turnosPendientes(): List<TurnoEntity>

    @Query("UPDATE turnos SET sincronizado = 1 WHERE id = :id AND exportado = :exportado AND horaFinReal IS :horaFin")
    suspend fun marcarTurnoSincronizado(id: Long, exportado: Boolean, horaFin: String?)

    @Query("SELECT * FROM turnos WHERE idRemoto = :idRemoto LIMIT 1")
    suspend fun buscarPorIdRemoto(idRemoto: Long): TurnoEntity?

    @Query("SELECT * FROM turnos WHERE fecha = :fecha")
    suspend fun listaTurnosDeFecha(fecha: String): List<TurnoEntity>

    @Query("SELECT * FROM conteos WHERE turnoId = :turnoId AND hora = :hora")
    suspend fun buscarConteo(turnoId: Long, hora: Int): ConteoAccesoEntity?

    @Query("SELECT * FROM conteos WHERE sincronizado = 0")
    suspend fun conteosPendientes(): List<ConteoAccesoEntity>

    @Query("SELECT COUNT(*) FROM conteos WHERE turnoId = :turnoId AND sincronizado = 0")
    suspend fun contarConteosPendientes(turnoId: Long): Int

    @Query(
        "UPDATE conteos SET sincronizado = 1 WHERE turnoId = :turnoId AND hora = :hora " +
                "AND hombres = :hombres AND mujeres = :mujeres AND menores = :menores " +
                "AND sinClasificar = :sinClasificar AND transito = :transito"
    )
    suspend fun marcarConteoSincronizado(
        turnoId: Long, hora: Int, hombres: Int, mujeres: Int,
        menores: Int, sinClasificar: Int, transito: Int
    )
}