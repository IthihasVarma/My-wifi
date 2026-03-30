package com.mywifi.feature.speedtest.data.repository

import com.mywifi.feature.speedtest.domain.model.SpeedTestResult
import com.mywifi.feature.speedtest.domain.repository.SpeedTestRepository
import com.mywifi.feature.speedtest.domain.repository.SpeedTestStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.InputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL

class SpeedTestRepositoryImpl : SpeedTestRepository {

    override fun runSpeedTest(): Flow<SpeedTestStatus> = flow {
        try {
            emit(SpeedTestStatus.TestingPing)
            val pingMs = measurePing("https://speed.cloudflare.com")
            
            emit(SpeedTestStatus.TestingDownload(pingMs))
            val downloadSpeed = measureDownload()
            
            emit(SpeedTestStatus.TestingUpload(pingMs, downloadSpeed))
            val uploadSpeed = measureUpload()

            val rating = computeRating(downloadSpeed)

            emit(SpeedTestStatus.Completed(
                SpeedTestResult(
                    pingMs = pingMs,
                    downloadMbps = downloadSpeed,
                    uploadMbps = uploadSpeed,
                    speedRating = rating
                )
            ))
        } catch (e: Exception) {
            emit(SpeedTestStatus.Error(e.message ?: "Speed test failed. Please check your connection and try again."))
        }
    }.flowOn(Dispatchers.IO)

    // Using HTTP HEAD to measure pure round-trip latency
    private fun measurePing(testUrl: String): Int {
        val url = URL(testUrl)
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "HEAD"
        connection.connectTimeout = 3000
        connection.readTimeout = 3000
        
        val startTime = System.currentTimeMillis()
        try {
            connection.connect()
            connection.responseCode
        } finally {
            connection.disconnect()
        }
        val endTime = System.currentTimeMillis()
        return (endTime - startTime).toInt()
    }

    private fun measureDownload(): Double {
        // Public 10MB test file from Cloudflare
        val url = URL("https://speed.cloudflare.com/__down?bytes=10485760")
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 5000
        connection.readTimeout = 10000

        val startTime = System.currentTimeMillis()
        var totalBytesRead = 0L

        try {
            val inputStream: InputStream = connection.inputStream
            val buffer = ByteArray(8192)
            var bytesRead: Int

            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                totalBytesRead += bytesRead
            }
            inputStream.close()
        } finally {
            connection.disconnect()
        }

        val endTime = System.currentTimeMillis()
        val durationSeconds = (endTime - startTime) / 1000.0

        if (durationSeconds <= 0) return 0.0
        val totalMegabits = (totalBytesRead * 8.0) / 1_000_000.0
        return totalMegabits / durationSeconds
    }

    private fun measureUpload(): Double {
        // httpbin.org is widely used for robust POST payload testing
        val url = URL("https://httpbin.org/post")
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.doOutput = true
        connection.connectTimeout = 5000
        connection.readTimeout = 10000
        connection.setRequestProperty("Content-Type", "application/octet-stream")

        // 2MB payload
        val payloadSize = 2 * 1024 * 1024 
        connection.setRequestProperty("Content-Length", payloadSize.toString())

        val startTime = System.currentTimeMillis()
        var totalBytesWritten = 0L

        try {
            val outputStream: OutputStream = connection.outputStream
            val buffer = ByteArray(8192) // dummy zeros stream
            var remaining = payloadSize

            while (remaining > 0) {
                val chunkSize = minOf(remaining, buffer.size)
                outputStream.write(buffer, 0, chunkSize)
                totalBytesWritten += chunkSize
                remaining -= chunkSize
            }
            outputStream.flush()
            outputStream.close()
            
            connection.responseCode
        } finally {
            connection.disconnect()
        }

        val endTime = System.currentTimeMillis()
        val durationSeconds = (endTime - startTime) / 1000.0

        if (durationSeconds <= 0) return 0.0
        val totalMegabits = (totalBytesWritten * 8.0) / 1_000_000.0
        return totalMegabits / durationSeconds
    }

    private fun computeRating(downloadSpeed: Double): String {
        return when {
            downloadSpeed < 10.0 -> "Slow"
            downloadSpeed in 10.0..50.0 -> "Good"
            downloadSpeed > 50.0 && downloadSpeed <= 150.0 -> "Very Good"
            else -> "Excellent" // 150+ Mbps
        }
    }
}
