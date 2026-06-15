package com.example.hoopmindapp.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.hoopmindapp.API.ApiPlaceholders
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchRecordScreen(onSaveClick: () -> Unit) {
    val bgColor = Color(0xFF1C1C1E)
    val orangeColor = Color(0xFFFF6A00)
    val darkCardColor = Color(0xFF28282B)
    val outlineColor = Color(0xFF4A4A4D)

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var homeScore by remember { mutableIntStateOf(0) }
    var awayScore by remember { mutableIntStateOf(0) }
    
    // Timer & Match State
    var isMatchStarted by remember { mutableStateOf(false) }
    var timeRemaining by remember { mutableIntStateOf(10 * 60) } // 10 minutes in seconds
    var shotClock by remember { mutableIntStateOf(24) } // 24 seconds shot clock
    var isTimerRunning by remember { mutableStateOf(false) }

    // Quick Input Players
    val players = listOf("4", "7", "10", "11", "14", "23", "30")
    var selectedPlayer by remember { mutableStateOf(players[0]) }

    // Voice State
    var isRecording by remember { mutableStateOf(false) }
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasMicPermission = isGranted
        if (!isGranted) {
            Toast.makeText(context, "음성 인식을 위해 마이크 권한이 필요합니다.", Toast.LENGTH_SHORT).show()
        }
    }

    val speechRecognizer = remember { SpeechRecognizer.createSpeechRecognizer(context) }

    DisposableEffect(Unit) {
        onDispose {
            speechRecognizer.destroy()
        }
    }

    // Timer Loop
    LaunchedEffect(isTimerRunning) {
        while (isTimerRunning && timeRemaining > 0) {
            delay(1000L)
            timeRemaining--
            if (shotClock > 0) {
                shotClock--
            } else {
                isTimerRunning = false
                shotClock = 24
            }
        }
        if (timeRemaining <= 0) {
            isTimerRunning = false
        }
    }

    // Voice Recognition Setup
    LaunchedEffect(Unit) {
        speechRecognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                isRecording = false
            }
            override fun onError(error: Int) {
                isRecording = false
            }
            override fun onResults(results: Bundle?) {
                isRecording = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    val spokenText = matches[0].replace(" ", "")
                    Toast.makeText(context, "인식됨: ${matches[0]}", Toast.LENGTH_SHORT).show()

                    val playerScorePattern = Regex("([0-9]+)번.*([0-9]+)(득점|점)")
                    val matchResult = playerScorePattern.find(spokenText)

                    if (matchResult != null) {
                        val playerNum = matchResult.groupValues[1]
                        val points = matchResult.groupValues[2].toInt()
                        
                        homeScore += points
                        shotClock = 24 // Reset shot clock on score
                        
                        // We request AI feedback in the background but we don't show the Live Feedback UI here anymore.
                        coroutineScope.launch {
                            val prompt = "농구 경기 중 우리 팀 $playerNum 번 선수가 방금 $points 득점을 올렸어. 이 상황에 대한 칭찬과 짤막한 경기 팁을 한 줄로 분석해줘."
                            ApiPlaceholders.requestGeminiFeedback(context, prompt)
                        }
                    } else {
                        if (spokenText.contains("2점") || spokenText.contains("이점")) { homeScore += 2; shotClock = 24 }
                        if (spokenText.contains("3점") || spokenText.contains("삼점")) { homeScore += 3; shotClock = 24 }
                    }
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // 1. Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Match Record",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Button(
                onClick = { 
                    isMatchStarted = true
                    isTimerRunning = true 
                    if(timeRemaining == 0) {
                        timeRemaining = 10 * 60
                        shotClock = 24
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                modifier = Modifier.height(36.dp)
            ) {
                Text("경기 시작", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
        
        Spacer(modifier = Modifier.height(20.dp))

        // 2. Timer & Shot Clock Board
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, outlineColor, RoundedCornerShape(16.dp))
                .background(darkCardColor, RoundedCornerShape(16.dp))
                .padding(20.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                // Clock Area
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.Center) {
                    val minutes = timeRemaining / 60
                    val seconds = timeRemaining % 60
                    Text(
                        text = String.format("%02d:%02d", minutes, seconds),
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = Color.White,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    // Shot Clock
                    Text(
                        text = String.format("%02d", shotClock),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = if (shotClock <= 5) Color.Red else orangeColor
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Timer Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    OutlinedButton(
                        onClick = { 
                            if(isMatchStarted) isTimerRunning = !isTimerRunning 
                            else Toast.makeText(context, "먼저 경기 시작을 눌러주세요.", Toast.LENGTH_SHORT).show()
                        },
                        border = BorderStroke(1.dp, Color.Gray),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.Transparent, contentColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) {
                        Text(if (isTimerRunning) "⏸ 시간 정지" else "▶ 시간 시작", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { 
                            isTimerRunning = false
                            Toast.makeText(context, "작전타임 요청", Toast.LENGTH_SHORT).show() 
                        },
                        border = BorderStroke(1.dp, Color.Gray),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.Transparent, contentColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) {
                        Text("⏱ 작전타임", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { shotClock = 24 },
                        border = BorderStroke(1.dp, Color.Gray),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.Transparent, contentColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.width(48.dp).height(44.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("24s", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    OutlinedButton(
                        onClick = { shotClock = 14 },
                        border = BorderStroke(1.dp, Color.Gray),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.Transparent, contentColor = Color.White),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.width(48.dp).height(44.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("14s", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 3. Scoreboard (HOME vs AWAY)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, orangeColor, RoundedCornerShape(16.dp))
                .background(darkCardColor, RoundedCornerShape(16.dp))
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // HOME
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text("HOME", color = Color.LightGray, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = String.format("%02d", homeScore),
                        color = orangeColor,
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row {
                        IconButton(
                            onClick = { if (homeScore > 0) homeScore-- },
                            modifier = Modifier.background(outlineColor, CircleShape).size(40.dp)
                        ) {
                            Text("-", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        IconButton(
                            onClick = { homeScore++; shotClock = 24 },
                            modifier = Modifier.background(orangeColor, CircleShape).size(40.dp)
                        ) {
                            Text("+", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Text(":", color = outlineColor, fontSize = 48.sp, fontWeight = FontWeight.Bold)

                // AWAY
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text("AWAY", color = Color.LightGray, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = String.format("%02d", awayScore),
                        color = Color.White,
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row {
                        IconButton(
                            onClick = { if (awayScore > 0) awayScore-- },
                            modifier = Modifier.background(outlineColor, CircleShape).size(40.dp)
                        ) {
                            Text("-", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        IconButton(
                            onClick = { awayScore++; shotClock = 24 },
                            modifier = Modifier.background(orangeColor, CircleShape).size(40.dp)
                        ) {
                            Text("+", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 4. Voice Input Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(darkCardColor, RoundedCornerShape(16.dp))
                .clickable {
                    val isSpeechAvailable = SpeechRecognizer.isRecognitionAvailable(context)
                    if (!isSpeechAvailable) {
                        Toast.makeText(context, "음성 인식을 사용할 수 없습니다. 하단의 빠른 입력을 사용하세요.", Toast.LENGTH_LONG).show()
                        return@clickable
                    }
                    if (hasMicPermission) {
                        if (isRecording) {
                            speechRecognizer.stopListening()
                            isRecording = false
                        } else {
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ko-KR")
                            }
                            speechRecognizer.startListening(intent)
                            isRecording = true
                        }
                    } else {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                }
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if(isRecording) "🔴" else "🎤", fontSize = 40.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isRecording) "Listening..." else "Voice Input (STT)",
                    color = if(isRecording) Color.Red else Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                if (!isRecording) {
                    Text("예: 7번 선수 2점슛", color = Color.Gray, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 5. Quick Input Section
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, outlineColor, RoundedCornerShape(16.dp))
                .background(darkCardColor, RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column {
                Text("선수 선택 (빠른 입력)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(12.dp))
                
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(players) { playerNum ->
                        val isSelected = selectedPlayer == playerNum
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedPlayer = playerNum },
                            label = { Text("NO.$playerNum", fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = orangeColor,
                                selectedLabelColor = Color.White,
                                containerColor = outlineColor,
                                labelColor = Color.LightGray
                            ),
                            border = null,
                            shape = CircleShape
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { 
                                homeScore += 1; shotClock = 24 
                                coroutineScope.launch {
                                    val prompt = "농구 경기 중 우리 팀 $selectedPlayer 번 선수가 자유투 1득점을 올렸어. 분석 리포트 용 데이터 저장."
                                    ApiPlaceholders.requestGeminiFeedback(context, prompt)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
                            modifier = Modifier.weight(1f).height(40.dp),
                            contentPadding = PaddingValues(0.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) { Text("+1점", fontWeight = FontWeight.Bold, fontSize = 12.sp) }

                        Button(
                            onClick = { 
                                homeScore += 2; shotClock = 24 
                                coroutineScope.launch {
                                    val prompt = "농구 경기 중 우리 팀 $selectedPlayer 번 선수가 방금 2득점을 올렸어. 분석 리포트 용 데이터 저장."
                                    ApiPlaceholders.requestGeminiFeedback(context, prompt)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
                            modifier = Modifier.weight(1f).height(40.dp),
                            contentPadding = PaddingValues(0.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) { Text("+2점", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                        
                        Button(
                            onClick = { 
                                homeScore += 3; shotClock = 24 
                                coroutineScope.launch {
                                    val prompt = "농구 경기 중 우리 팀 $selectedPlayer 번 선수가 멋진 3점슛을 넣었어! 분석 리포트 용 데이터 저장."
                                    ApiPlaceholders.requestGeminiFeedback(context, prompt)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
                            modifier = Modifier.weight(1f).height(40.dp),
                            contentPadding = PaddingValues(0.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) { Text("+3점", fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { 
                                shotClock = 14 
                                coroutineScope.launch {
                                    val prompt = "농구 경기 중 우리 팀 $selectedPlayer 번 선수가 리바운드를 잡았어. 분석 리포트 용 데이터 저장."
                                    ApiPlaceholders.requestGeminiFeedback(context, prompt)
                                }
                                Toast.makeText(context, "${selectedPlayer}번 리바운드!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = outlineColor),
                            modifier = Modifier.weight(1f).height(40.dp),
                            contentPadding = PaddingValues(0.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) { Text("+REB", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp) }

                        Button(
                            onClick = { 
                                coroutineScope.launch {
                                    val prompt = "농구 경기 중 우리 팀 $selectedPlayer 번 선수가 어시스트를 기록했어. 분석 리포트 용 데이터 저장."
                                    ApiPlaceholders.requestGeminiFeedback(context, prompt)
                                }
                                Toast.makeText(context, "${selectedPlayer}번 어시스트!", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = outlineColor),
                            modifier = Modifier.weight(1f).height(40.dp),
                            contentPadding = PaddingValues(0.dp),
                            shape = RoundedCornerShape(8.dp)
                        ) { Text("+AST", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp) }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Save Button
        Button(
            onClick = onSaveClick,
            colors = ButtonDefaults.buttonColors(containerColor = darkCardColor),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(60.dp)
        ) {
            Text("경기 종료 및 저장", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}