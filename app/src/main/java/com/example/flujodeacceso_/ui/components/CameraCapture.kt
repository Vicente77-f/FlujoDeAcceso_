package com.example.flujodeacceso_.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.io.File

/**
 * Cámara dentro de la app (CameraX). Primero pide el permiso CAMERA;
 * con permiso muestra la vista previa y guarda la foto en files/fotos/<carpeta>.
 */
@Composable
fun CameraCapture(
    carpeta: String,                    // subcarpeta dentro de files/fotos, por ejemplo "puestos"
    onImageCaptured: (Uri) -> Unit,     // se llama con la ruta de la foto guardada
    onClose: () -> Unit,                // cerrar sin tomar foto
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // ¿Ya tiene permiso? Se revisa al abrir
    var tienePermiso by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }

    // Muestra el diálogo del sistema "¿Permitir que la app tome fotos?"
    val lanzadorPermiso = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { concedido -> tienePermiso = concedido }
    )

    // Al aparecer, si no tiene permiso, lo pide
    LaunchedEffect(Unit) {
        if (!tienePermiso) lanzadorPermiso.launch(Manifest.permission.CAMERA)
    }

    // El botón "atrás" del teléfono cierra la cámara, no la pantalla
    BackHandler(onBack = onClose)

    if (tienePermiso) {
        VistaPreviaCamara(carpeta, onImageCaptured, onClose, modifier)
    } else {
        Column(
            modifier = modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Para fotografiar el puesto se necesita permiso de cámara",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { lanzadorPermiso.launch(Manifest.permission.CAMERA) }) {
                Text("Conceder permiso")
            }
            TextButton(onClick = onClose) { Text("Volver") }
        }
    }
}

@Composable
private fun VistaPreviaCamara(
    carpeta: String,
    onImageCaptured: (Uri) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var lente by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var capturando by remember { mutableStateOf(false) }

    // Vista donde CameraX dibuja la imagen en vivo
    val previewView = remember {
        PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
    }
    // Caso de uso que toma la foto
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }

    // Une la cámara al ciclo de vida de la pantalla; se repite al cambiar de lente
    DisposableEffect(lente) {
        val proveedorFuture = ProcessCameraProvider.getInstance(context)
        proveedorFuture.addListener({
            val proveedor = proveedorFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }
            val selector = CameraSelector.Builder().requireLensFacing(lente).build()
            try {
                proveedor.unbindAll()
                proveedor.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture)
            } catch (e: Exception) {
                Toast.makeText(context, "No se pudo abrir esa cámara", Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(context))

        // Al salir de la pantalla se libera la cámara
        onDispose {
            if (proveedorFuture.isDone) proveedorFuture.get().unbindAll()
        }
    }

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())

        IconButton(
            onClick = onClose,
            modifier = Modifier.align(Alignment.TopStart).padding(16.dp)
        ) {
            Icon(Icons.Filled.Close, contentDescription = "Cerrar cámara", tint = Color.White)
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 40.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {
                lente = if (lente == CameraSelector.LENS_FACING_BACK) {
                    CameraSelector.LENS_FACING_FRONT
                } else {
                    CameraSelector.LENS_FACING_BACK
                }
            }) {
                Icon(Icons.Filled.Cameraswitch, contentDescription = "Cambiar cámara", tint = Color.White)
            }

            FloatingActionButton(onClick = {
                if (!capturando) {
                    capturando = true
                    tomarFoto(
                        context = context,
                        imageCapture = imageCapture,
                        carpeta = carpeta,
                        onExito = { uri ->
                            capturando = false
                            onImageCaptured(uri)
                        },
                        onError = {
                            capturando = false
                            Toast.makeText(context, "No se pudo guardar la foto", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }) {
                if (capturando) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Filled.PhotoCamera, contentDescription = "Tomar foto")
                }
            }

            Spacer(modifier = Modifier.size(48.dp)) // equilibra la fila
        }
    }
}

/** Guarda la foto en files/fotos/<carpeta>/img_<hora>.jpg (carpeta privada de la app). */
private fun tomarFoto(
    context: Context,
    imageCapture: ImageCapture,
    carpeta: String,
    onExito: (Uri) -> Unit,
    onError: (ImageCaptureException) -> Unit
) {
    val directorio = File(context.filesDir, "fotos/$carpeta").apply { mkdirs() }
    val archivo = File(directorio, "img_${System.currentTimeMillis()}.jpg")
    val opciones = ImageCapture.OutputFileOptions.Builder(archivo).build()

    imageCapture.takePicture(
        opciones,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(resultado: ImageCapture.OutputFileResults) {
                onExito(Uri.fromFile(archivo))
            }

            override fun onError(error: ImageCaptureException) {
                onError(error)
            }
        }
    )
}