/*
 * 작성자: 김윤우 (학번: 20222339)
 * 
 * [안드로이드 스튜디오 파일 배치 가이드]
 * 이 파일의 위치: app/src/main/java/com/example/hoopmind/data/MatchRecord.kt
 * 
 * [설명]
 * Room 데이터베이스의 테이블 역할을 하는 Entity 클래스입니다.
 * 하나의 농구 경기 기록(MatchRecord)을 담습니다.
 */
package com.example.hoopmind.data
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "match_records")
data class MatchRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val date: String,          // 경기 날짜 (예: "2026-06-09")
    val location: String,      // 경기 장소 GPS 기반 플레이스홀더 텍스트
    val points: Int,           // 득점
    val rebounds: Int,         // 리바운드
    val assists: Int,          // 어시스트
    val aiFeedback: String?    // Gemini 코칭 피드백 저장용 필드 (기본값 null)
)