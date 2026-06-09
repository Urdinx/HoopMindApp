/*
 * 작성자: 김윤우 (학번: 20222339)
 * * [안드로이드 스튜디오 파일 배치 가이드]
 * 이 파일의 위치: app/src/main/java/com/example/hoopmindapp/MainActivity.kt
 *
 * [설명]
 * 앱의 메인 진입점(Entry Point)입니다.
 * Compose Navigation을 활용하여 4개의 주요 화면(경기 기록, 과거 기록, 세부 기록, AI 분석) 간의
 * 이동 로직을 관리하며, 하단 바(Bottom Navigation)를 제어합니다.
 */
package com.example.hoopmindapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.hoopmindapp.ui.AiCoachScreen
import com.example.hoopmindapp.ui.MatchDetailScreen
import com.example.hoopmindapp.ui.MatchHistoryScreen
import com.example.hoopmindapp.ui.MatchRecordScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MainAppScreen()
        }
    }
}

@Composable
fun MainAppScreen() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                // 1. 경기 기록하기 탭
                NavigationBarItem(
                    selected = currentRoute == "record",
                    onClick = {
                        navController.navigate("record") {
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Text("🏀") },
                    label = { Text("기록하기") }
                )
                // 2. 내 경기 기록 리스트 탭 (세부 화면에 들어가 있을 때도 불빛 유지)
                NavigationBarItem(
                    selected = currentRoute == "history" || currentRoute?.startsWith("detail") == true,
                    onClick = {
                        navController.navigate("history") {
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Text("📋") },
                    label = { Text("내 기록") }
                )
                // 3. AI 코치 리포트 탭
                NavigationBarItem(
                    selected = currentRoute == "ai_coach",
                    onClick = {
                        navController.navigate("ai_coach") {
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Text("🤖") },
                    label = { Text("AI 코치") }
                )
            }
        }
    ) { innerPadding ->
        // 앱의 화면들이 전환되는 실제 네비게이션 영역
        NavHost(
            navController = navController,
            startDestination = "record",
            modifier = Modifier.padding(innerPadding)
        ) {
            // [화면 1] 경기 기록 화면
            composable("record") {
                MatchRecordScreen(
                    onSaveClick = {
                        navController.navigate("history") {
                            popUpTo("record") { inclusive = true }
                        }
                    }
                )
            }

            // [화면 2] 내 경기 기록 리스트 화면 (onMatchClick 에러 해결 반영!)
            composable("history") {
                MatchHistoryScreen(
                    onAiCoachClick = {
                        navController.navigate("ai_coach")
                    },
                    onMatchClick = { matchId ->
                        navController.navigate("detail/$matchId")
                    }
                )
            }

            // [화면 2-1] 특정 경기 세부 기록 화면
            composable(
                route = "detail/{matchId}",
                arguments = listOf(navArgument("matchId") { type = NavType.IntType })
            ) { backStackEntry ->
                val matchId = backStackEntry.arguments?.getInt("matchId") ?: 0
                MatchDetailScreen(
                    matchId = matchId,
                    onBackClick = { navController.popBackStack() }
                )
            }

            // [화면 3] AI 코칭 리포트 화면
            composable("ai_coach") {
                AiCoachScreen()
            }
        }
    }
}