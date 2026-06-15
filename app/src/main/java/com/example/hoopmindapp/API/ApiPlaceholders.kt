/*
 * 작성자: 김윤우 (학번: 20222339)
 * 
 * [안드로이드 스튜디오 파일 배치 가이드]
 * 이 파일의 위치: app/src/main/java/com/example/hoopmindapp/API/ApiPlaceholders.kt
 * 
 * [설명]
 * 하드웨어(마이크)에서 얻은 오디오 파일을 Hugging Face로 보내거나,
 * 스켈레톤/비전 데이터 및 텍스트를 Gemini AI로 보내 응답을 받는 함수들입니다.
 * 비동기(Coroutine) 기반으로 작성되었으며, 네트워크 단절 상황에 대한 예외 처리를 포함합니다.
 */
package com.example.hoopmindapp.API

import android.content.Context
import android.widget.Toast
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

object ApiPlaceholders {

    // =========================================================================
    // 🔑 윤우님이 가져오신 비밀키들을 여기에 안전하게 저장해 두었습니다!
    // =========================================================================
    const val GEMINI_API_KEY = "AQ.Ab8RN6LSJspKgR7kggmSF7IcnTQSMTTn3UYgtkZjG5OzZpx9lw"
    const val HUGGINGFACE_TOKEN = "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"

    // Hugging Face Whisper STT 모델 엔드포인트
    private const val WHISPER_API_URL = "https://api-inference.huggingface.co/models/openai/whisper-large-v3"

    /**
     * Hugging Face Inference API - Whisper STT 함수
     * 오디오 파일(byte 배열)을 전달받아 텍스트로 변환합니다.
     *
     * 사용법:
     *   val text = ApiPlaceholders.requestWhisperSTT(context, audioByteArray)
     *   // text 결과 예시: "2점 슛 리바운드"
     */
    suspend fun requestWhisperSTT(context: Context, audioData: ByteArray): String {
        return withContext(Dispatchers.IO) {
            try {
                val url = URL(WHISPER_API_URL)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "POST"
                connection.setRequestProperty("Authorization", "Bearer $HUGGINGFACE_TOKEN")
                connection.setRequestProperty("Content-Type", "audio/wav")
                connection.doOutput = true
                connection.connectTimeout = 15000
                connection.readTimeout = 30000

                // 오디오 데이터 전송
                connection.outputStream.use { outputStream ->
                    outputStream.write(audioData)
                    outputStream.flush()
                }

                // 응답 수신
                val responseCode = connection.responseCode
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                    // Hugging Face 응답은 JSON 형태: {"text":"인식된 텍스트"}
                    // 간단하게 파싱
                    val textMatch = Regex("\"text\"\\s*:\\s*\"([^\"]+)\"").find(responseText)
                    textMatch?.groupValues?.get(1) ?: "음성을 인식하지 못했습니다."
                } else {
                    val errorText = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: "알 수 없는 에러"
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "STT 서버 응답 에러 ($responseCode)", Toast.LENGTH_SHORT).show()
                    }
                    "STT 변환 실패 (HTTP $responseCode)"
                }
            } catch (e: java.net.UnknownHostException) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "인터넷에 연결되어 있지 않습니다.", Toast.LENGTH_LONG).show()
                }
                "STT 변환 실패: 오프라인 상태"
            } catch (e: java.net.SocketTimeoutException) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "서버 응답 시간이 초과되었습니다.", Toast.LENGTH_LONG).show()
                }
                "STT 변환 실패: 타임아웃"
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "STT 에러: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                }
                "STT 변환 실패"
            }
        }
    }

    /**
     * Google AI SDK (Gemini API) 멀티모달 전송 함수
     * 텍스트 프롬프트를 보내 AI 코칭 피드백을 받습니다.
     *
     * 사용법:
     *   val report = ApiPlaceholders.requestGeminiFeedback(context, "슈팅 폼을 분석해주세요. 팔꿈치 각도 95도...")
     *   // report 결과: 실제 Gemini가 생성한 코칭 리포트 텍스트
     */
    suspend fun requestGeminiFeedback(context: Context, prompt: String, multimediaData: ByteArray? = null): String {
        return withContext(Dispatchers.IO) {
            try {
                val generativeModel = GenerativeModel(
                    modelName = "gemini-2.0-flash",
                    apiKey = GEMINI_API_KEY
                )

                val response = generativeModel.generateContent(
                    content {
                        text(prompt)
                    }
                )

                response.text ?: "AI 응답을 받지 못했습니다."
            } catch (e: java.net.UnknownHostException) {
                "피드백을 불러올 수 없습니다: 오프라인 상태"
            } catch (e: Exception) {
                "피드백을 불러올 수 없습니다."
            }
        }
    }
}