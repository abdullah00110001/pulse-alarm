package com.pulsealarm.app.ui.exercise

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.pulsealarm.app.PulseAlarmApp
import com.pulsealarm.app.data.local.entity.AlarmEventEntity
import com.pulsealarm.app.domain.model.ExerciseType
import com.pulsealarm.app.domain.rep.FormState
import com.pulsealarm.app.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun ExerciseScreen(
    exercise: ExerciseType,
    requiredReps: Int,
    alarmId: Long,
    onComplete: (reps: Int, formScore: Int) -> Unit
) {
    val ctx = LocalContext.current
    val app = ctx.applicationContext as PulseAlarmApp
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasCamera by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    // পুশ-আপ = Back camera (সাইড ভিউয়ের জন্য)। স্কোয়াট = Front camera।
    var useBack by remember { mutableStateOf(exercise == ExerciseType.PUSHUP) }
    var poseUpdate by remember { mutableStateOf<PoseUpdate?>(null) }
    var completed by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted -> hasCamera = granted }
    val scope = rememberCoroutineScope()
    val startMs = remember { System.currentTimeMillis() }

    LaunchedEffect(Unit) { if (!hasCamera) launcher.launch(Manifest.permission.CAMERA) }

    LaunchedEffect(poseUpdate?.reps, requiredReps) {
        val reps = poseUpdate?.reps ?: 0
        if (!completed && reps >= requiredReps) {
            completed = true
            scope.launch {
                app.alarmEventRepository.insert(
                    AlarmEventEntity(alarmId = alarmId, scheduledAt = startMs, ringAt = startMs, startAt = startMs,
                        finishAt = System.currentTimeMillis(), repsDone = reps, repsRequired = requiredReps,
                        exerciseType = exercise.name, result = "COMPLETED", formScore = poseUpdate?.formScore ?: 100)
                )
            }
            onComplete(reps, poseUpdate?.formScore ?: 100)
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        if (!hasCamera) {
            Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Camera permission needed", color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Text("Allow camera access to count your reps.", color = TextMuted, textAlign = TextAlign.Center)
                Spacer(Modifier.height(24.dp))
                Button(onClick = { launcher.launch(Manifest.permission.CAMERA) },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentAmber, contentColor = AccentText)) { Text("Allow camera") }
            }
            return@Box
        }

        key(useBack) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { c ->
                    // FILL_CENTER — ছবির মতো ফুল স্ক্রিন, স্কেলিটন ১:১ মিলবে
                    val previewView = PreviewView(c).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
                    val fut = ProcessCameraProvider.getInstance(c)
                    fut.addListener({
                        val provider = fut.get()
                        val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                        val analysis = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .setTargetResolution(android.util.Size(640, 480))
                                .build()
                        analysis.setAnalyzer(ContextCompat.getMainExecutor(c), PoseAnalyzer(exercise) { poseUpdate = it })
                        val selector = if (useBack) CameraSelector.DEFAULT_BACK_CAMERA else CameraSelector.DEFAULT_FRONT_CAMERA
                        provider.unbindAll()
                        provider.bindToLifecycle(lifecycleOwner, selector, preview, analysis)
                    }, ContextCompat.getMainExecutor(c))
                    previewView
                }
            )
        }

        // Overlay
        poseUpdate?.frame?.let { frame ->
            SkeletonOverlay(frame = frame,
                formState = poseUpdate?.formState ?: FormState.NORMAL,
                mirror = !useBack)  // ফ্রন্টে আয়না, ব্যাকে নরমাল
        }

        // Counter + message
        Column(
            Modifier.align(Alignment.TopCenter).padding(top = 70.dp)
                .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("${if (exercise == ExerciseType.PUSHUP) "Push-ups" else "Squats"}: ${poseUpdate?.reps ?: 0} / $requiredReps",
                color = TextPrimary, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            poseUpdate?.formMessage?.let {
                Text(it, color = when (poseUpdate?.formState) {
                    FormState.PERFECT -> Success; FormState.NORMAL -> AccentAmber; else -> Danger
                }, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        // সাইড ভিউ গাইড
        Text("Place phone on floor • side view • 2-3 m away",
            color = TextMuted, fontSize = 12.sp,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 90.dp))

        // ক্যামেরা স্যুইচ
        Button(onClick = { useBack = !useBack },
            modifier = Modifier.align(Alignment.BottomStart).padding(24.dp).height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SurfaceDark, contentColor = TextPrimary),
            shape = RoundedCornerShape(12.dp)) { Text(if (useBack) "🔄 Front" else "🔄 Back", fontSize = 13.sp) }
    }
}
