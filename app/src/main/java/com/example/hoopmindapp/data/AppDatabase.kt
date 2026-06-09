/*
 * 작성자: 김윤우 (학번: 20222339)
 *
 * [안드로이드 스튜디오 파일 배치 가이드]
 * 이 파일의 위치: app/src/main/java/com/example/hoopmind/data/AppDatabase.kt
 *
 * [설명]
 * Room 데이터베이스를 총괄하는 클래스입니다. 싱글톤 패턴을 통해 앱 전체에서 하나의 DB 인스턴스만 유지하도록 설계되었습니다.
 */
package com.example.hoopmind.data
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
@Database(entities = [MatchRecord::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun matchDao(): MatchDao
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "hoopmind_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}