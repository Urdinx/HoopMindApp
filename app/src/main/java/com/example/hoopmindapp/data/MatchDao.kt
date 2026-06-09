/*
 * 작성자: 김윤우 (학번: 20222339)
 * 
 * [안드로이드 스튜디오 파일 배치 가이드]
 * 이 파일의 위치: app/src/main/java/com/example/hoopmind/data/MatchDao.kt
 * 
 * [설명]
 * Room 데이터베이스에서 경기 기록 데이터에 접근하기 위한 Data Access Object (DAO)입니다.
 * 쿼리문과 데이터 삽입, 업데이트 함수들이 정의되어 있습니다.
 */
package com.example.hoopmind.data
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
@Dao
interface MatchDao {
    // 새로운 경기 기록 추가
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: MatchRecord)
    // 전체 경기 기록을 최신순(id 역순 등)으로 가져오기 (Flow를 통해 실시간 UI 업데이트)
    @Query("SELECT * FROM match_records ORDER BY id DESC")
    fun getAllMatches(): Flow<List<MatchRecord>>
    // 특정 경기에 AI 피드백 내용만 업데이트
    @Query("UPDATE match_records SET aiFeedback = :feedback WHERE id = :matchId")
    suspend fun updateAiFeedback(matchId: Int, feedback: String)
}
