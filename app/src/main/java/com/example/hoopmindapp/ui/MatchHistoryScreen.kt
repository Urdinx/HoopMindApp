package com.example.hoopmindapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MatchHistoryScreen(
    onAiCoachClick: () -> Unit,
    onMatchClick: (Int) -> Unit
) {
    val bgColor = Color(0xFF1C1C1E)
    val cardColor = Color(0xFF28282B)
    val orangeColor = Color(0xFFFF6A00)
    val outlineColor = Color(0xFF4A4A4D)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "< 뒤로 가기", color = Color.Gray, fontSize = 14.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "경기 기록 목록", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = "내 경기 기록", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = orangeColor)

        Spacer(modifier = Modifier.height(24.dp))

        // Average Stats Card
        Card(
            modifier = Modifier.fillMaxWidth().border(2.dp, orangeColor, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = cardColor),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                AvgStatColumn("14.6", "평균 득점", orangeColor)
                AvgStatColumn("6.4", "평균 리바운드", Color.White)
                AvgStatColumn("4.0", "평균 어시스트", Color.White)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Match List
        MatchCard("2026.05.16", "사직 야외 코트", 15, 5, 3, 15, onMatchClick, cardColor, orangeColor, outlineColor)
        Spacer(modifier = Modifier.height(16.dp))
        MatchCard("2026.05.13", "동의대 농구장", 8, 10, 1, 8, onMatchClick, cardColor, orangeColor, outlineColor)
        Spacer(modifier = Modifier.height(16.dp))
        MatchCard("2026.05.10", "광안리 코트", 20, 3, 7, 20, onMatchClick, cardColor, orangeColor, outlineColor)

        Spacer(modifier = Modifier.height(32.dp))

        // AI Coach Button
        Button(
            onClick = onAiCoachClick,
            colors = ButtonDefaults.buttonColors(containerColor = orangeColor),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
        ) {
            Text("📈 AI 슛폼 분석 보기", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun AvgStatColumn(value: String, label: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, color = valueColor, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
fun MatchCard(
    date: String,
    location: String,
    pts: Int,
    reb: Int,
    ast: Int,
    totalPts: Int,
    onMatchClick: (Int) -> Unit,
    cardColor: Color,
    orangeColor: Color,
    outlineColor: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onMatchClick(1) }
            .border(1.dp, outlineColor, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = date, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "📍 $location", color = Color.Gray, fontSize = 14.sp)
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(text = totalPts.toString(), color = orangeColor, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text(text = " pts", color = Color.Gray, fontSize = 14.sp, modifier = Modifier.padding(bottom = 4.dp))
                }
            }
            
            HorizontalDivider(color = outlineColor, modifier = Modifier.padding(vertical = 12.dp))
            
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                SmallStatColumn(pts.toString(), "득점")
                SmallStatColumn(reb.toString(), "리바운드")
                SmallStatColumn(ast.toString(), "어시스트")
            }
        }
    }
}

@Composable
fun SmallStatColumn(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(text = label, color = Color.Gray, fontSize = 12.sp)
    }
}