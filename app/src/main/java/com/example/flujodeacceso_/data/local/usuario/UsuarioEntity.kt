package com.example.flujodeacceso_.data.local.usuario

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.flujodeacceso_.model.Rol
import com.example.flujodeacceso_.model.Usuario

@Entity(
    tableName = "usuarios",
    indices = [Index(value = ["correo"], unique = true)]
)
data class UsuarioEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val nombre: String,
    val correo: String,
    val rol: Rol,
    val claveHash: String
)

fun UsuarioEntity.aModelo(): Usuario =
    Usuario(id = id, nombre = nombre, correo = correo, rol = rol)