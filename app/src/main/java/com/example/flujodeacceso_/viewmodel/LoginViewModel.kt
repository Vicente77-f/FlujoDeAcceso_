package com.example.flujodeacceso_.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.flujodeacceso_.data.local.database.AppDatabase
import com.example.flujodeacceso_.data.repository.SesionRepository
import com.example.flujodeacceso_.data.repository.UsuarioRepository
import com.example.flujodeacceso_.domain.validation.validarClave
import com.example.flujodeacceso_.domain.validation.validarCorreo
import com.example.flujodeacceso_.model.LoginUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = UsuarioRepository(AppDatabase.obtener(application).usuarioDao())

    private val _estado = MutableStateFlow(LoginUiState())
    val estado: StateFlow<LoginUiState> = _estado

    fun onCorreoChange(valor: String) {
        _estado.update { it.copy(correo = valor, errorCorreo = null, errorGeneral = null) }
    }

    fun onClaveChange(valor: String) {
        _estado.update { it.copy(clave = valor, errorClave = null, errorGeneral = null) }
    }

    fun iniciarSesion() {
        val actual = _estado.value
        if (actual.cargando) return

        val errorCorreo = validarCorreo(actual.correo)
        val errorClave = validarClave(actual.clave)
        if (errorCorreo != null || errorClave != null) {
            _estado.update { it.copy(errorCorreo = errorCorreo, errorClave = errorClave) }
            return
        }

        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, errorGeneral = null) }
            val resultado = repositorio.iniciarSesion(actual.correo, actual.clave)
            resultado.getOrNull()?.let { usuario -> SesionRepository.iniciar(usuario) }
            _estado.update {
                resultado.fold(
                    onSuccess = { usuario -> it.copy(cargando = false, usuarioIngresado = usuario) },
                    onFailure = { error -> it.copy(cargando = false, errorGeneral = error.message) }
                )
            }
        }
    }

    fun onNavegacionRealizada() {
        _estado.value = LoginUiState()
    }
}