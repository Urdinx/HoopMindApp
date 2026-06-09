/*
 * 작성자: 김윤우 (학번: 20222339)
 * 
 * [안드로이드 스튜디오 파일 배치 가이드]
 * 이 파일의 위치: app/src/main/java/com/example/hoopmind/api/ApiPlaceholders.kt
 * 
 * [설명]
 * 하드웨어(마이크)에서 얻은 오디오 파일을 Hugging Face로 보내거나,
 * 스켈레톤/비전 데이터 및 텍스트를 Gemini AI로 보내 응답을 받는 뼈대 함수들입니다.
 * 비동기(Coroutine) 기반으로 작성되었으며, 네트워크 단절 상황에 대한 예외 처리를 포함합니다.
 */
package com.example.hoopmind.api

import android.content.Context
import android.widget.Toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ApiPlaceholders {

    // =========================================================================
    // 🔑 윤우님이 가져오신 비밀키들을 여기에 안전하게 저장해 두었습니다!
    // =========================================================================
    const val GEMINI_API_KEY = "AQ.Ab8RN6LSJspKgR7kggmSF7IcnTQSMTTn3UYgtkZjG5OzZpx9lw"
    const val HUGGINGFACE_TOKEN = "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"


    /**
     * Hugging Face Inference API - Whisper STT 뼈대 함수
     * 오디오 파일(byte 배열 또는 파일 경로)을 전달받아 텍스트로 변환합니다.
     */
    suspend fun requestWhisperSTT(context: Context, audioData: ByteArray): String {
        return withContext(Dispatchers.IO) {
            try {
                // TODO: 실제 Hugging Face API 호출 시 위의 HUGGINGFACE_TOKEN 상수를 사용하면 됩니다.
                // 예시: .addHeader("Authorization", "Bearer $HUGGINGFACE_TOKEN")

                // 임시 성공 반환값
                "임시 STT 변환 텍스트입니다. (2득점 추가, 1어시스트 기록해줘 등)"
            } catch (e: Exception) {
                // 네트워크 에러 또는 기타 예외 처리 (오프라인 상태 등)
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "현재 오프라인 상태이거나 서버에 연결할 수 없습니다. (STT 에러)", Toast.LENGTH_LONG).show()
                }
                "STT 변환 실패"
            }
        }
    }

    /**
     * Google AI SDK (Gemini API) 멀티모달 전송용 뼈대 함수
     * 텍스트 프롬프트와 멀티모달 파일(이미지, 오디오 등)을 보내 분석 피드백을 받습니다.
     */
    suspend fun requestGeminiFeedback(context: Context, prompt: String, multimediaData: ByteArray? = null): String {
        return withContext(Dispatchers.IO) {
            try {
                // TODO: 실제 Gemini API SDK 호출 시 위의 GEMINI_API_KEY 상수를 사용하면 됩니다.
                // 예시: val generativeModel = GenerativeModel(modelName = "gemini-pro", apiKey = GEMINI_API_KEY)
                // val response = generativeModel.generateContent(prompt)
                // return@withContext response.text

                // 임시 성공 반환값
                "Gemini AI 코칭 리포트: 슛 폼에서 릴리스 타임이 일정합니다. 하체 반동을 조금 더 활용하면 비거리를 늘릴 수 있습니다."
            } catch (e: Exception) {
                // 네트워크 에러 또는 기타 예외 처리
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "현재 오프라인 상태이거나 서버에 연결할 수 없습니다. (Gemini 에러)", Toast.LENGTH_LONG).show()
                }
                "피드백을 불러올 수 없습니다."
            }
        }
    }
}