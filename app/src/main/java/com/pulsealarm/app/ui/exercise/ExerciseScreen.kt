package com.pulsealarm.app.ui.exercise

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.pulsealarm.app.PulseAlarmApp
import com.pulsealarm.app.data.local.entity.AlarmEventEntity
import com.pulsealarm.app.domain.model.ExerciseType
import com.pulsealarm.app.domain.model.SetupState
import com.pulsealarm.app.domain.model.ViewMode
import com.pulsealarm.app.domain.rep.FormState
import com.pulsealarm.app.domain.rep.RepThresholdsTable
import com.pulsealarm.app.ui.theme.*
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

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
    var viewMode by remember { mutableStateOf(ViewMode.SIDE) }
    var useBack  by remember { mutableStateOf(true) }

    var minRepMs by remember { mutableStateOf(900L) }
    var minYMove by remember { mutableStateOf(0.05f) }
    var downAngle by remember { mutableStateOf(95f) }
    var upAngle   by remember { mutableStateOf(155f) }
    var showPanel by remember { mutableStateOf(false) }

    var analyzerRef by remember { mutableStateOf<PoseAnalyzer?>(null) }
    var poseUpdate by remember { mutableStateOf<PoseUpdate?>(null) }
    var completed by remember { mutableStateOf(false) }
    var setupFrames by remember { mutableStateOf(0) }
    var setupPassed by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { g -> hasCamera = g }
    val scope = rememberCoroutineScope()
    val startMs = remember { System.currentTimeMillis() }

    // হ্যাপটিক + সাউন্ড
    val vibrator: Vibrator? = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else @Suppress("DEPRECATION") (ctx.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator)
    }
    val tone = remember { ToneGenerator(AudioManager.STREAM_MUSIC, 80) }

    fun buzz() {
        vibrator?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                it.vibrate(VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE))
            } else @Suppress("DEPRECATION") it.vibrate(40)
        }
        tone.startTone(ToneGenerator.TONE_PROP_BEEP, 80)
    }

    LaunchedEffect(Unit) { if (!hasCamera) launcher.launch(Manifest.permission.CAMERA) }

    LaunchedEffect(viewMode, minRepMs, minYMove, downAngle, upAngle) {
        val base = RepThresholdsTable.forExercise(exercise, viewMode)
        analyzerRef?.updateView(viewMode)
        analyzerRef?.updateThresholds(base.copy(
            downAngle = downAngle, upAngle = upAngle,
            minRepMs = minRepMs, minYMove = minYMove
        ))
    }

    // Setup পাস হলে ৩ সেকেন্ডের মধ্যে কাউন্টার চালু
    LaunchedEffect(poseUpdate?.setupState) {
        val s = poseUpdate?.setupState ?: SetupState.CHECKING
        if (s == SetupState.READY) {
            setupFrames++
            if (setupFrames >= 15) setupPassed = true
        } else { setupFrames = 0 }
    }

    // রেপ হলে buzz + completion
    LaunchedEffect(poseUpdate?.reps, requiredReps) {
        val reps = poseUpdate?.reps ?: 0
        if (poseUpdate?.counted == true) buzz()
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
                Spacer(Modifier.height(12.dp)); Text("Allow camera access.", color = TextMuted)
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
                    val previewView = PreviewView(c).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
                    val fut = ProcessCameraProvider.getInstance(c)
                    fut.addListener({
                        val provider = fut.get()
                        val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                        val analysis = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .setTargetResolution(android.util.Size(640, 480)).build()
                        val analyzer = PoseAnalyzer(exercise, viewMode) { poseUpdate = it }
                        analyzerRef = analyzer
                        analysis.setAnalyzer(ContextCompat.getMainExecutor(c), analyzer)
                        val selector = if (useBack) CameraSelector.DEFAULT_BACK_CAMERA else CameraSelector.DEFAULT_FRONT_CAMERA
                        provider.unbindAll()
                        provider.bindToLifecycle(lifecycleOwner, selector, preview, analysis)
                    }, ContextCompat.getMainExecutor(c))
                    previewView
                }
            )
        }

        poseUpdate?.frame?.let { frame ->
            SkeletonOverlay(frame = frame, formState = poseUpdate?.formState ?: FormState.NORMAL, mirror = !useBack)
        }

        // ── টপ কাউন্টার ──
        Column(
            Modifier.align(Alignment.TopCenter).padding(top = 50.dp)
                .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("${if (exercise == ExerciseType.PUSHUP) "Push-ups" else "Squats"}: ${poseUpdate?.reps ?: 0} / $requiredReps",
                color = TextPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            poseUpdate?.formMessage?.let {
                Text(it, color = when (poseUpdate?.formState) {
                    FormState.PERFECT -> Success; FormState.NORMAL -> AccentAmber; else -> Danger
                }, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            poseUpdate?.let {
                Text("angle=${"%.0f".format(it.angle)}° · setup=${it.setupState}",
                    color = TextMuted, fontSize = 10.sp)
            }
        }

        // ── Setup Check ওভারলে (READY না হলে) ──
        if (!setupPassed) {
            Box(
                Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                val msg = when (poseUpdate?.setupState) {
                    SetupState.READY -> "Setup looks good ✓\nStarting…"
                    SetupState.NO_BODY -> "Show your full body"
                    SetupState.TOO_FAR -> "Move phone closer"
                    SetupState.TOO_CLOSE -> "Move phone back"
                    else -> "Checking setup…"
                }
                Column(
                    Modifier.background(SurfaceDark, RoundedCornerShape(16.dp)).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(msg, color = CreamHeading, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text("View: ${poseUpdate?.detectedView ?: ViewMode.UNKNOWN} (your switch: $viewMode)",
                        color = AccentAmber, fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Side view: put phone 2-3m to your side on floor\nFront view: phone in front, waist height",
                        color = TextMuted, fontSize = 12.sp)
                }
            }
        }

        // ── Adjust টগল ──
        TextButton(
            onClick = { showPanel = !showPanel },
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 24.dp, end = 8.dp)
        ) { Text(if (showPanel) "Hide ⚙" else "Adjust ⚙", color = AccentAmber, fontSize = 12.sp) }

        if (showPanel) {
            Column(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .padding(12.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Btn(if (viewMode == ViewMode.SIDE) "Side ✓" else "Side", viewMode == ViewMode.SIDE) {
                        viewMode = ViewMode.SIDE; useBack = true
                    }
                    Btn(if (viewMode == ViewMode.FRONT) "Front ✓" else "Front", viewMode == ViewMode.FRONT) {
                        viewMode = ViewMode.FRONT; useBack = false
                    }
                    Btn("Reset", false) { analyzerRef?.resetCounter(); setupPassed = false; setupFrames = 0 }
                    Btn("Pass ✓", false) { setupPassed = true }
                }
                Spacer(Modifier.height(8.dp))
                SliderRow("Min rep (ms)", minRepMs.toFloat(), 400f..2000f) { minRepMs = it.roundToInt().toLong() }
                SliderRow("Down angle (°)", downAngle, 70f..130f) { downAngle = it }
                SliderRow("Up angle (°)", upAngle, 130f..175f) { upAngle = it }
                SliderRow("Front motion", minYMove, 0.02f..0.15f) { minYMove = it }
            }
        }
    }
}

@Composable
private fun Btn(text: String, active: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (active) AccentAmber else SurfaceDark,
            contentColor = if (active) AccentText else TextPrimary
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.height(36.dp)
    ) { Text(text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun SliderRow(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth()) {
            Text(label, color = TextMuted, fontSize = 11.sp, modifier = Modifier.weight(1f))
            Text("%.2f".format(value), color = AccentAmber, fontSize = 11.sp)
        }
        Slider(
            value = value, onValueChange = onChange, valueRange = range,
            modifier = Modifier.fillMaxWidth().height(32.dp),
            colors = SliderDefaults.colors(
                thumbColor = AccentAmber, activeTrackColor = AccentAmber, inactiveTrackColor = BorderDark
            )
        )
    }
}
