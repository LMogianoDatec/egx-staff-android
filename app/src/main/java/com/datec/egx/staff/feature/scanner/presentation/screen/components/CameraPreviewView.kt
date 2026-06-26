package com.datec.egx.staff.feature.scanner.presentation.screen.components

import android.util.Log
import android.util.Size
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicReference

// Zona de detección: igual que iOS (82% del lado menor de la imagen).
// El marco visible en pantalla es ~68%; el 7% extra de cada lado da tolerancia
// para leer un QR que aún no está del todo centrado.
private const val SCAN_FRACTION = 0.82f

@OptIn(ExperimentalGetImage::class)
@Composable
fun CameraPreviewView(
    torchEnabled: Boolean,
    isScanning: Boolean,
    onQRDetected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    // Restrict to QR only — ML Kit skips all other symbologies, far less CPU.
    val scanner = remember {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
        BarcodeScanning.getClient(options)
    }
    // Camera ref reused across recompositions so torch toggles don't re-bind.
    val cameraRef = remember { AtomicReference<Camera?>(null) }
    // Read on the analysis thread each frame; always fresh, no stale capture.
    val scanningState = rememberUpdatedState(isScanning)

    DisposableEffect(Unit) {
        onDispose {
            analysisExecutor.shutdown()
            scanner.close()
        }
    }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            }

            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                // Cap analysis resolution: 720p is plenty for QR and far
                // cheaper to run ML Kit on than full-sensor frames.
                val resolutionSelector = ResolutionSelector.Builder()
                    .setResolutionStrategy(
                        ResolutionStrategy(
                            Size(1280, 720),
                            ResolutionStrategy.FALLBACK_RULE_CLOSEST_LOWER_THEN_HIGHER
                        )
                    )
                    .build()

                val imageAnalysis = ImageAnalysis.Builder()
                    .setResolutionSelector(resolutionSelector)
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build().also { analysis ->
                        analysis.setAnalyzer(analysisExecutor) { imageProxy ->
                            // Skip ML Kit inference while not actively scanning
                            // (result dialog open / processing) — saves battery.
                            if (!scanningState.value) {
                                imageProxy.close()
                                return@setAnalyzer
                            }
                            val mediaImage = imageProxy.image
                            if (mediaImage != null) {
                                val w = imageProxy.width.toFloat()
                                val h = imageProxy.height.toFloat()
                                val side = minOf(w, h) * SCAN_FRACTION
                                val scanLeft = ((w - side) / 2f).toInt()
                                val scanTop = ((h - side) / 2f).toInt()
                                val scanRight = ((w + side) / 2f).toInt()
                                val scanBottom = ((h + side) / 2f).toInt()

                                val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                                scanner.process(image)
                                    .addOnSuccessListener { barcodes ->
                                        barcodes
                                            .firstOrNull { barcode ->
                                                (barcode.valueType == Barcode.TYPE_TEXT || barcode.rawValue != null) &&
                                                    barcode.boundingBox?.intersects(scanLeft, scanTop, scanRight, scanBottom) != false
                                            }
                                            ?.rawValue?.let { onQRDetected(it) }
                                    }
                                    .addOnCompleteListener { imageProxy.close() }
                            } else {
                                imageProxy.close()
                            }
                        }
                    }

                try {
                    cameraProvider.unbindAll()
                    val camera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageAnalysis
                    )
                    cameraRef.set(camera)
                    camera.cameraControl.enableTorch(torchEnabled)
                } catch (e: Exception) {
                    Log.e("CameraPreview", "Failed to bind camera", e)
                }
            }, ContextCompat.getMainExecutor(ctx))

            previewView
        },
        update = {
            // Only toggle torch on the already-bound camera; no re-bind.
            cameraRef.get()?.cameraControl?.enableTorch(torchEnabled)
        },
        modifier = modifier
    )
}
