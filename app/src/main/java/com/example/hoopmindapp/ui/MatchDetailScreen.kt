/*
 * 작성자: 김윤우 (학번: 20222339)
 * * [안드로이드 스튜디오 파일 배치 가이드]
 * 이 파일의 위치: app/src/main/java/com/example/hoopmindapp/ui/MatchDetailScreen.kt
 * * [설명]
 * 화면 2-1 [경기 세부 기록 화면]: 특정 경기를 클릭했을 때 나오는 화면.
 * 우리 팀과 상대 팀의 전체 선수 스탯(이름, 등번호, 득점 등)을 표 형태로 보여줍니다.
 */
package com.example.hoopmindapp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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

// UI 출력을 위한 더미 데이터 클래스
data class PlayerStat(val name: String, val number: Int, val pts: Int, val reb: Int, val ast: Int)

@Composable
fun MatchDetailScreen(matchId: Int, onBackClick: () -> Unit) {
    val bgColor = Color(0xFF1C1C1E)
    val cardColor = Color(0xFF28282B)
    val outlineColor = Color(0xFF4A4A4D)
    val orangeAccent = Color(0xFFFF6A00)
    val blueAccent = Color(0xFF4D90FF)

    // 임시 더미 데이터
    val ourTeam = listOf(
        PlayerStat("김윤우", 10, 12, 4, 2),
        PlayerStat("이동현", 11, 8, 2, 5),
        PlayerStat("박민수", 7, 0, 1, 0)
    )
    val opponentTeam = listOf(
        PlayerStat("최강림", 23, 15, 6, 1),
        PlayerStat("정우성", 14, 5, 2, 2)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // 뒤로가기 및 타이틀
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBackClick) {
                Text("< 뒤로", color = Color.Gray, fontSize = 16.sp)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text("경기 세부 기록", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(24.dp))
        // 우리 팀 스탯 테이블
        Text("🔵 HOME", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = blueAccent)
        Spacer(modifier = Modifier.height(8.dp))
        TeamStatTable(players = ourTeam, cardColor = cardColor, outlineColor = outlineColor)

        Spacer(modifier = Modifier.height(32.dp))
        // 상대 팀 스탯 테이블
        Text("🔴 AWAY", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = orangeAccent)
        Spacer(modifier = Modifier.height(8.dp))
        TeamStatTable(players = opponentTeam, cardColor = cardColor, outlineColor = outlineColor)

        Spacer(modifier = Modifier.height(32.dp))

        // AI 경기 분석 피드백
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("🤖", fontSize = 24.sp)
            Spacer(modifier = Modifier.width(8.dp))
            Text("AI 경기 코칭 리포트", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth().border(2.dp, Color(0xFF5C4DFF), RoundedCornerShape(12.dp)),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF151520)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Gemini AI 분석 결과", color = Color(0xFF5C4DFF), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(12.dp))
                Text("• 7번 선수의 미드레인지 슛 감각이 매우 좋았습니다.\n• 상대 23번 선수의 돌파를 허용하는 횟수가 많았습니다. 골밑 수비 보강이 필요합니다.\n• 11번 선수의 클러치 3점 슛이 승부를 결정지었습니다. 훌륭한 팀플레이!", color = Color.LightGray, fontSize = 14.sp, lineHeight = 22.sp)
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun TeamStatTable(players: List<PlayerStat>, cardColor: Color, outlineColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth().border(2.dp, outlineColor, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // 테이블 헤더
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("선수", modifier = Modifier.weight(2f), color = Color.Gray, fontWeight = FontWeight.Bold)
                Text("Pts", modifier = Modifier.weight(1f), color = Color.Gray, fontWeight = FontWeight.Bold)
                Text("Reb", modifier = Modifier.weight(1f), color = Color.Gray, fontWeight = FontWeight.Bold)
                Text("Ast", modifier = Modifier.weight(1f), color = Color.Gray, fontWeight = FontWeight.Bold)
            }
            HorizontalDivider(color = outlineColor, modifier = Modifier.padding(vertical = 8.dp))

            // 선수 리스트
            players.forEach { player ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${player.name} (#${player.number})", modifier = Modifier.weight(2f), color = Color.White)
                    Text("${player.pts}", modifier = Modifier.weight(1f), color = Color.White, fontWeight = FontWeight.Bold)
                    Text("${player.reb}", modifier = Modifier.weight(1f), color = Color.LightGray)
                    Text("${player.ast}", modifier = Modifier.weight(1f), color = Color.LightGray)
                }
            }
        }
    }
}