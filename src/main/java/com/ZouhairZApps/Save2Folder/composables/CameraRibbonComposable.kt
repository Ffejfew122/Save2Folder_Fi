package com.ZouhairZApps.Save2Folder.composables

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.camera.core.Camera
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import com.ZouhairZApps.Save2Folder.ui.theme.ThemeColors
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.ZouhairZApps.Save2Folder.R
import java.util.concurrent.Executors
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.ZouhairZApps.Save2Folder.ui.theme.FlashYellow

@Composable
fun CameraRibbonContent(
    folderUri: Uri,
    onPhotoTaken: (Uri) -> Unit,
    onClose: () -> Unit,
    isVisible: Boolean
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var isCapturing by remember { mutableStateOf(false) }
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
    }

    var imageCapture: ImageCapture? by remember { mutableStateOf(null) }
    var camera: Camera? by remember { mutableStateOf(null) }
    var isFlashOn by remember { mutableStateOf(false) }
    val previewView = remember { PreviewView(context) }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    // Handle lifecycle events to pause/resume camera
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP -> {
                    try {
                        ProcessCameraProvider.getInstance(context).get().unbindAll()
                    } catch (e: Exception) {
                        Log.e("CameraRibbon", "Error unbinding camera on pause/stop", e)
                    }
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            try {
                ProcessCameraProvider.getInstance(context).get().unbindAll()
                cameraExecutor.shutdown()
            } catch (e: Exception) {
                Log.e("CameraRibbon", "Error disposing camera", e)
            }
        }
    }

    // Setup camera when visible and has permission
    LaunchedEffect(isVisible, hasPermission) {
        if (isVisible && hasPermission) {
            try {
                val cameraProvider = ProcessCameraProvider.getInstance(context).get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val rotation = previewView.display?.rotation ?: android.view.Surface.ROTATION_0
                imageCapture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY) // NEW (more robust)
                    .setTargetRotation(rotation)                                  // NEW
                    .build()

                val selector = CameraSelector.DEFAULT_BACK_CAMERA
                cameraProvider.unbindAll()
                camera = cameraProvider.bindToLifecycle(
                    lifecycleOwner, selector, preview, imageCapture
                )
            } catch (exc: Exception) {
                Log.e("CameraRibbon", "Camera binding failed", exc)
                Toast.makeText(context, context.getString(R.string.camera_setup_failed), Toast.LENGTH_SHORT).show()
            }
        }
    }
    LaunchedEffect(isVisible) {
        if (!isVisible) {
            try {
                ProcessCameraProvider.getInstance(context).get().unbindAll()
            } catch (e: Exception) {
                Log.e("CameraRibbon", "Error unbinding camera on dismiss", e)
            }
        }
    }

    fun takePhoto() {
        val rootUriString = context.getSharedPreferences("Save2FolderSettings", Context.MODE_PRIVATE)
            .getString("rootFolderUri", null)
        if (rootUriString != null && folderUri.toString() == rootUriString) {
            Toast.makeText(context, context.getString(R.string.select_folder_first), Toast.LENGTH_LONG).show()
            return
        }
        val capture = imageCapture ?: run {
            Toast.makeText(context, context.getString(R.string.camera_not_ready), Toast.LENGTH_SHORT).show()
            return
        }

        val destFolder = DocumentFile.fromTreeUri(context, folderUri)
        if (destFolder == null || !destFolder.canWrite()) {
            Toast.makeText(context, context.getString(R.string.error_write_to_folder), Toast.LENGTH_SHORT).show()
            return
        }

        val fileName = "IMG_${System.currentTimeMillis()}.jpg"
        val newFile = destFolder.createFile("image/jpeg", fileName)
        if (newFile == null) {
            Toast.makeText(context, context.getString(R.string.error_create_file), Toast.LENGTH_SHORT).show()
            return
        }

        // prevent unbind while saving (add isCapturing state as we discussed)
        isCapturing = true
        capture.targetRotation = previewView.display?.rotation ?: android.view.Surface.ROTATION_0

        // Open SAF stream with a truncating mode (some providers need this)
        val os = try {
            // "rwt" = read/write + truncate; if not supported, fall back to "w"
            context.contentResolver.openOutputStream(newFile.uri, "rwt")
                ?: context.contentResolver.openOutputStream(newFile.uri, "w")
        } catch (e: Exception) {
            Log.e("CameraRibbon", "openOutputStream failed", e)
            null
        }

        if (os == null) {
            isCapturing = false
            Toast.makeText(context, context.getString(R.string.error_create_file), Toast.LENGTH_SHORT).show()
            return
        }

        // IMPORTANT: do NOT close `os`; CameraX will close it after writing
        val outputOptions = ImageCapture.OutputFileOptions.Builder(os).build()

        val mainExecutor = ContextCompat.getMainExecutor(context)
        capture.takePicture(
            outputOptions,
            mainExecutor,
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    isCapturing = false
                    Log.d("CameraRibbon", "Photo saved to: ${newFile.uri}")
                    onPhotoTaken(newFile.uri)
                    Toast.makeText(context, context.getString(R.string.photo_saved), Toast.LENGTH_SHORT).show()
                }
                override fun onError(exception: ImageCaptureException) {
                    isCapturing = false
                    Log.e("CameraRibbon", "Photo capture failed", exception)
                    Toast.makeText(context, context.getString(R.string.error_saving_photo, exception.message), Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    fun toggleFlash() {
        camera?.let {
            if (it.cameraInfo.hasFlashUnit()) {
                isFlashOn = !isFlashOn
                it.cameraControl.enableTorch(isFlashOn)
            } else {
                Toast.makeText(context, context.getString(R.string.flash_not_available), Toast.LENGTH_SHORT).show()
            }
        }
    }

    if (!hasPermission) {
        // Permission not granted
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Camera,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = ThemeColors.NeutralGray
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.camera_permission_required),
                color = ThemeColors.NeutralGray
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    // In a real app, you'd request permission here
                    // For now, we'll just show a message
                    permissionLauncher.launch(Manifest.permission.CAMERA)                }
            ) {
                Text(stringResource(R.string.grant_permission))
            }
        }
    } else {
        // Camera preview with controls
        Box(modifier = Modifier.fillMaxSize()) {
            // Camera preview
            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize()
            )

            // Close button (top right)
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .background(ThemeColors.PureBlack.copy(alpha = 0.5f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.cd_close_camera),
                    tint = ThemeColors.PureWhite
                )
            }

            // Camera controls (bottom)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Flash toggle
                IconButton(
                    onClick = { toggleFlash() },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(ThemeColors.PureBlack.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = stringResource(R.string.flash_symbol),
                        color = if (isFlashOn) FlashYellow else ThemeColors.PureWhite.copy(alpha = 0.7f),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Capture button
                Button(
                    onClick = { takePhoto() },
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = ThemeColors.PureWhite,
                        contentColor = ThemeColors.PureBlack
                    ),
                    shape = CircleShape,
                    modifier = Modifier.size(72.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Camera,
                        contentDescription = stringResource(R.string.take_photo_button),
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Spacer for symmetry
                Spacer(modifier = Modifier.size(48.dp))
            }
        }
    }
}

