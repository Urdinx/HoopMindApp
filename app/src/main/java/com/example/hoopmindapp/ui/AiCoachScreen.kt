package com.example.hoopmindapp.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.border
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat

@Composable
fun AiCoachScreen() {
    val bgColor = Color(0xFF1C1C1E)
    val cardColor = Color(0xFF28282B)
    val orangeColor = Color(0xFFFF6A00)
    val outlineColor = Color(0xFF4A4A4D)
    
    var isCameraActive by remember { mutableStateOf(false) }
    var hasCameraPermission by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        if (isGranted) {
            isCameraActive = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "< 뒤로 가기", color = Color.Gray, fontSize = 14.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "AI 퍼포먼스 코칭 ✨", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = "✨ AI Powered by Gemini ♊", color = orangeColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(24.dp))

        // Camera Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(400.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(cardColor)
                .border(2.dp, orangeColor, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (isCameraActive && hasCameraPermission) {
                // Camera Preview
                AndroidView(
                    factory = { ctx ->
                        val previewView = PreviewView(ctx)
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.setSurfaceProvider(previewView.surfaceProvider)
                            }
                            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                            try {
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    cameraSelector,
                                    preview
                                )
                            } catch (exc: Exception) {
                                // Handle exception
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                        previewView
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // Overlay for AI Analysis and Shot Tracker
                Box(modifier = Modifier.fillMaxSize()) {
                    // Top Left AI Analyzing Badge
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(16.dp)
                            .background(Color(0x88000000), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("⚡ AI 궤적 및 동작 분석 중...", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    // Top Right Success Rate Badge (15/16)
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp)
                            .background(orangeColor.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("🎯 15 / 16", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    
                    // Center Targeting Bracket (Visual mock for tracking)
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(200.dp)
                            .border(2.dp, Color(0x8800FF00), RoundedCornerShape(16.dp))
                    )
                }
            } else {
                // Placeholder when camera is off
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📷", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("카메라가 꺼져 있습니다", color = Color.White, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("촬영 시작 버튼을 눌러주세요", color = Color.Gray, fontSize = 12.sp)
                }
            }

            // Start Camera Button (Overlay at bottom left)
            if (!isCameraActive) {
                Button(
                    onClick = {
                        when (PackageManager.PERMISSION_GRANTED) {
                            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) -> {
                                hasCameraPermission = true
                                isCameraActive = true
                            }
                            else -> {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text("📹 촬영 시작", color = Color.White, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = { isCameraActive = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text("⏹ 촬영 종료", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))

        // 슛폼 상세 분석
        Text(text = "슛폼 상세 분석", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(16.dp))
        AnalysisItem("⚠️", "팔꿈치 각도: 95° ", "(약간 벌어짐 ⚠️)", Color(0xFFB08C10), Color(0xFF2A230A))
        Spacer(modifier = Modifier.height(8.dp))
        AnalysisItem("✅", "릴리즈 타이밍: 좋음 ✅", "", Color(0xFF10B04A), Color(0xFF0A2A14))
        Spacer(modifier = Modifier.height(8.dp))
        AnalysisItem("✅", "무릎 굴곡: 적절함 ✅", "", Color(0xFF10B04A), Color(0xFF0A2A14))
        Spacer(modifier = Modifier.height(8.dp))
        AnalysisItem("✅", "발 위치: 균형 잡힘 ✅", "", Color(0xFF10B04A), Color(0xFF0A2A14))

        Spacer(modifier = Modifier.height(32.dp))

        // Gemini AI 코치 리포트
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("✨", fontSize = 20.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Gemini AI 코치 리포트", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Spacer(modifier = Modifier.height(16.dp))
        CoachReportItem("🎯 최근 경기 분석: 어시스트가 늘고 있습니다. 팀 플레이가 훌륭하네요! 지난 3경기 평균 어시스트 3.7개로 상승세입니다.", Color(0xFF325091), Color(0xFF11172A))
        Spacer(modifier = Modifier.height(12.dp))
        CoachReportItem("⚡ 개선 포인트: 후반 득점력이 떨어지는 경향이 보입니다. 체력 훈련을 병행하시면 4쿼터 득점 효율이 개선될 것입니다.", Color(0xFF915932), Color(0xFF2A1911))
        Spacer(modifier = Modifier.height(12.dp))
        CoachReportItem("🏀 슈팅 코칭: 슈팅 시 팔꿈치를 90도로 유지하세요. 현재 95도로 약간 벌어져 있어 슛 정확도에 영향을 줍니다. 손목 스냅을 더 강하게 사용하세요.", Color(0xFF6B3291), Color(0xFF1D112A))

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun AnalysisItem(icon: String, text: String, subText: String, borderColor: Color, bgColor: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 16.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text, color = Color.White, fontSize = 14.sp)
            if (subText.isNotEmpty()) {
                Text(subText, color = borderColor, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun CoachReportItem(text: String, borderColor: Color, bgColor: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .padding(16.dp)
    ) {
        Text(text, color = Color.White, fontSize = 14.sp, lineHeight = 22.sp)
    }
}