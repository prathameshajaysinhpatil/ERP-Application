package com.example.balaji_earthmovers.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

/**
 * Client for OCR.Space Free Online OCR API (https://ocr.space/ocrapi)
 * Supports multilingual text recognition, numerals, receipts, slips, and documents.
 */
object OcrSpaceClient {
    private const val TAG = "OcrSpaceClient"
    private const val OCR_API_URL = "https://api.ocr.space/parse/image"
    const val DEFAULT_FREE_API_KEY = "helloworld"

    /**
     * Checks if active internet connection is available.
     */
    fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val network = connectivityManager.activeNetwork ?: return false
            val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        } else {
            @Suppress("DEPRECATION")
            val activeNetworkInfo = connectivityManager.activeNetworkInfo
            @Suppress("DEPRECATION")
            activeNetworkInfo != null && activeNetworkInfo.isConnected
        }
    }

    /**
     * Scales down high-resolution bitmaps to prevent network timeouts and stay well within
     * OCR.space free tier limits (< 1MB) while preserving text clarity.
     */
    private fun scaleBitmapDown(bitmap: Bitmap, maxDimension: Int = 1600): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxDimension && height <= maxDimension) {
            return bitmap
        }
        val ratio = width.toFloat() / height.toFloat()
        val newWidth: Int
        val newHeight: Int
        if (width > height) {
            newWidth = maxDimension
            newHeight = (maxDimension / ratio).toInt()
        } else {
            newHeight = maxDimension
            newWidth = (maxDimension * ratio).toInt()
        }
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }

    /**
     * Sends the bitmap to https://ocr.space/parse/image using multipart/form-data.
     * Returns recognized text string, or null if network error / API error occurs.
     */
    suspend fun recognizeTextOnline(
        bitmap: Bitmap,
        apiKey: String = DEFAULT_FREE_API_KEY,
        language: String = "eng"
    ): Result<String> = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val scaledBitmap = scaleBitmapDown(bitmap)
            val byteStream = ByteArrayOutputStream()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 85, byteStream)
            val imageBytes = byteStream.toByteArray()

            val boundary = "====BalajiOcrBoundary${System.currentTimeMillis()}===="
            val lineEnd = "\r\n"
            val twoHyphens = "--"

            val url = URL(OCR_API_URL)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doInput = true
                doOutput = true
                useCaches = false
                connectTimeout = 15000
                readTimeout = 25000
                setRequestProperty("Connection", "Keep-Alive")
                setRequestProperty("User-Agent", "BalajiEarthmovers/1.0 (Android)")
                setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
            }

            DataOutputStream(connection.outputStream).use { output ->
                // Helper to write a form text field
                fun writeFormField(fieldName: String, value: String) {
                    output.writeBytes(twoHyphens + boundary + lineEnd)
                    output.writeBytes("Content-Disposition: form-data; name=\"$fieldName\"$lineEnd")
                    output.writeBytes("Content-Type: text/plain; charset=UTF-8$lineEnd")
                    output.writeBytes(lineEnd)
                    output.write(value.toByteArray(StandardCharsets.UTF_8))
                    output.writeBytes(lineEnd)
                }

                writeFormField("apikey", apiKey)
                writeFormField("language", language)
                writeFormField("isOverlayRequired", "false")
                writeFormField("detectOrientation", "true")
                writeFormField("scale", "true")
                // OCREngine 2 provides superior recognition for receipts, bills, Marathi/Hindi & English numbers
                writeFormField("OCREngine", "2")

                // File part
                output.writeBytes(twoHyphens + boundary + lineEnd)
                output.writeBytes("Content-Disposition: form-data; name=\"file\"; filename=\"document.jpg\"$lineEnd")
                output.writeBytes("Content-Type: image/jpeg$lineEnd")
                output.writeBytes(lineEnd)
                output.write(imageBytes)
                output.writeBytes(lineEnd)

                // End of multipart
                output.writeBytes(twoHyphens + boundary + twoHyphens + lineEnd)
                output.flush()
            }

            val responseCode = connection.responseCode
            val responseStream: InputStream = if (responseCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream ?: connection.inputStream
            }

            val responseString = responseStream.bufferedReader(StandardCharsets.UTF_8).use { it.readText() }
            Log.d(TAG, "OCR.Space Response ($responseCode): $responseString")

            if (responseCode !in 200..299) {
                return@withContext Result.failure(
                    Exception("OCR.space server error HTTP $responseCode: $responseString")
                )
            }

            val json = JSONObject(responseString)
            val isErrored = json.optBoolean("IsErroredOnProcessing", false)
            if (isErrored) {
                val errorMsg = json.optJSONArray("ErrorMessage")?.let { arr ->
                    (0 until arr.length()).joinToString("; ") { arr.getString(it) }
                } ?: json.optString("ErrorMessage", "Unknown OCR.space processing error")
                return@withContext Result.failure(Exception(errorMsg))
            }

            val parsedResults = json.optJSONArray("ParsedResults")
            if (parsedResults == null || parsedResults.length() == 0) {
                return@withContext Result.failure(Exception("No parsed results returned from OCR.space"))
            }

            val firstResult = parsedResults.getJSONObject(0)
            val parsedText = firstResult.optString("ParsedText", "").replace("\r\n", "\n").trim()

            if (parsedText.isBlank()) {
                return@withContext Result.failure(Exception("No text detected in document image"))
            }

            Result.success(parsedText)
        } catch (e: Exception) {
            Log.e(TAG, "Online OCR request failed", e)
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }
}
