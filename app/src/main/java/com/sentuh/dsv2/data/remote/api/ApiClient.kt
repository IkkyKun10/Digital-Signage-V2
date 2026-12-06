package com.sentuh.dsv2.data.remote.api

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import com.sentuh.dsv2.data.remote.payload.BandwidthPayload
import com.sentuh.dsv2.data.remote.payload.LoginPayload
import com.sentuh.dsv2.data.remote.payload.MediaParamsPayload
import com.sentuh.dsv2.data.remote.payload.RegisterPayload
import com.sentuh.dsv2.data.remote.payload.StatusDownloadPayload
import com.sentuh.dsv2.data.utils.FileUtils
import io.ktor.client.HttpClient
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileNotFoundException
import java.net.URL
import java.util.concurrent.TimeUnit

/**
 * @author riezky maisyar
 */

class ApiClient(
    private val httpClient: HttpClient
) {
    suspend fun getContentMedia(
        hostUrl: String,
        templateId: String,
        deviceId: String,
        isCampaign: Boolean = false,
        fromChangeTemplate: Boolean = false
    ): HttpResponse {
        return if (isCampaign) {
            httpClient.get(hostUrl + ApiEndPoint.getTemplateWithDownloadWhenIsCampaignEndpoint(templateId))
        } else if (fromChangeTemplate) {
            httpClient.get(hostUrl + ApiEndPoint.changeTemplateWithDownloadEndpoint(templateId))
        } else {
            httpClient.get(hostUrl + ApiEndPoint.downloadContentEndpoint(deviceId, templateId))
        }
    }

    suspend fun login(
        hostUrl: String,
        loginPayload: LoginPayload
    ): HttpResponse {
        return httpClient.post(hostUrl + ApiEndPoint.API_LOGIN) {
            contentType(ContentType.Application.Json)
            setBody(loginPayload) // or u can use mapOf("username" to username, "password" to password)
        }
    }

    suspend fun registerDevice(
        registerPayload: RegisterPayload,
        hostUrl: String,
        token: String
    ): HttpResponse {
        return httpClient.post(hostUrl + ApiEndPoint.API_REGISTER_DEVICE) {
            header("Authorization", "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(registerPayload)
        }
    }

    suspend fun checkVersionTemplateDevice(
        hostUrl: String,
        devicedId: String
    ) : HttpResponse {
        return httpClient.get(
            hostUrl + ApiEndPoint.checkTemplateVersionEndpoint(devicedId)
        ) {
            contentType(ContentType.Application.Json)
        }
    }

    suspend fun getTimeServer(
        hostUrl: String,
        deviceId: String
    ): HttpResponse {
        return httpClient.get(hostUrl + ApiEndPoint.timeServerEndpoint(deviceId)) {
            contentType(ContentType.Application.Json)
        }
    }

    suspend fun sendMediaAnalytics(
        hostUrl: String,
        payload: MediaParamsPayload,
        token: String
    ) : HttpResponse {
        return httpClient.post(
            hostUrl + ApiEndPoint.mediaAnalyticsEndpoint()
        ) {
            header("Authorization", "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(payload)
        }
    }

    suspend fun getCampaignSchedule(
        hostUrl: String,
        deviceId: String,
        token: String
    ) : HttpResponse {
        return httpClient.get(hostUrl + ApiEndPoint.campaignCheckEndpoint(deviceId)) {
            header("Authorization", "Bearer $token")
            contentType(ContentType.Application.Json)
        }
    }

    suspend fun getTemplateInfo(
        hostUrl: String,
        templateId: String
    ) : HttpResponse {
        return httpClient.get(hostUrl + ApiEndPoint.templateEndpoint(templateId)) {
            contentType(ContentType.Application.Json)
        }
    }

    suspend fun sendBandwidthData(
        hostUrl: String,
        payload: BandwidthPayload
    ) : HttpResponse {
        return httpClient.post(hostUrl + ApiEndPoint.bandwidthEndpoint()) {
            contentType(ContentType.Application.Json)
            setBody(payload)
        }
    }

    suspend fun updateStatusDownload(
        hostUrl: String,
        payload: StatusDownloadPayload
    ) : HttpResponse {
        return httpClient.post(hostUrl + ApiEndPoint.updateStatusDownloadEndpoint()) {
            contentType(ContentType.Application.Json)
            setBody(payload)
        }
    }

    suspend fun searchTemplate(
        hostUrl: String,
        token: String,
        query: String
    ) : HttpResponse {
        return httpClient.get(hostUrl + ApiEndPoint.apiSearchTemplateEndpoint()) {
            header("Authorization", "Bearer $token")
            contentType(ContentType.Application.Json)
            url {
                parameter("search", query)
            }
        }
    }

    suspend fun uploadCaptureScreen(
        hostUrl: String,
        deviceId: String,
        file: File,
        token: String
    ): HttpResponse {
        return httpClient.submitFormWithBinaryData(
            url = hostUrl + ApiEndPoint.captureScreenEnpoint(),
            formData = formData {
                append("device_id", deviceId)
                append("file", file.readBytes(), Headers.build {
                    append("Authorization", "Bearer $token")
                    append(HttpHeaders.ContentType, "image/jpeg")
                    append(HttpHeaders.ContentDisposition, "filename=\"${file.name}\"")
                })
            }
        )
    }

    fun downloadVideo(
        urlDownload: String,
        nameFile: String,
        context: Context,
        onFinish: (filePath: String) -> Unit
    ) {
        val resolver = context.contentResolver
        val contentValues = ContentValues()
        val directory = FileUtils.dirResource

        // Cek apakah file sudah ada
        val existingUri: Uri? = resolver.query(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            arrayOf(MediaStore.MediaColumns._ID),
            "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} = ?",
            arrayOf(nameFile, directory),
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID))
                ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id)
            } else {
                null
            }
        }

        // Hapus file jika sudah ada
        existingUri?.let {
            resolver.delete(it, null, null)
        }

        contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, nameFile)
        contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
        contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, directory)

        val uri: Uri? =
            resolver.insert(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI, // MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL // "external")
                contentValues
            )

        uri?.let {
            URL(urlDownload).openStream().use { inputStream ->
                resolver.openOutputStream(it)?.use { outputStream ->
                    inputStream.copyTo(outputStream)
                    onFinish("$directory/$nameFile")
                }
            }
        }
    }

    fun downloadImage(
        urlDownload: String,
        nameFile: String,
        context: Context,
        onFinish: (filePath: String) -> Unit
    ) {
        val resolver = context.contentResolver
        val contentValues = ContentValues()
        val directory = FileUtils.dirResource

        val existingUri: Uri? = resolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            arrayOf(MediaStore.MediaColumns._ID),
            "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} = ?",
            arrayOf(nameFile, directory),
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID))
                ContentUris.withAppendedId(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id)
            } else {
                null
            }
        }

        existingUri?.let {
            resolver.delete(it, null, null)
        }

        val mimeType = when {
            nameFile.endsWith(".jpg", true) -> "image/jpeg"
            nameFile.endsWith(".png", true) -> "image/png"
            else -> "image/jpeg"
        }

        contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, nameFile)
        contentValues.put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
        contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, directory)
        val uri: Uri? =
            resolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI, // MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL // "external")
                contentValues
            )

        uri?.let {
            URL(urlDownload).openStream().use { inputStream ->
                resolver.openOutputStream(it)?.use { outputStream ->
                    inputStream.copyTo(outputStream)
                    onFinish("$directory/$nameFile")
                }
            }
        }
    }

    suspend fun downloadFileContent(
        urlDownload: String,
        nameFile: String,
        context: Context,
        isCampaign: Boolean = false,
        onFinish: (filePath: String) -> Unit
    ) {
        val resolver = context.contentResolver
        val contentValues = ContentValues()
        val directory = if (isCampaign) {
            "${Environment.DIRECTORY_DOWNLOADS}/NewSentuhOS/Campaign/Resources"
        } else "${Environment.DIRECTORY_DOWNLOADS}/NewSentuhOS/Resources"

        val existingUri: Uri? = resolver.query(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaStore.Downloads.EXTERNAL_CONTENT_URI
            } else {
                MediaStore.Files.getContentUri("external")
            },
            arrayOf(MediaStore.MediaColumns._ID),
            "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} = ?",
            arrayOf(nameFile, directory),
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID))
                ContentUris.withAppendedId(MediaStore.Files.getContentUri("external"), id)
            } else {
                null
            }
        }

        existingUri?.let {
            resolver.delete(it, null, null)
            Log.d("ApiClient", "File with URI $it has been deleted")
        } ?: Log.d("ApiClient", "No existing file found for $nameFile")

        val mimeType = when {
            nameFile.endsWith(".jpg", true) -> "image/jpeg"
            nameFile.endsWith(".png", true) -> "image/png"
            nameFile.endsWith(".mp4", true) -> "video/mp4"
            nameFile.endsWith(".mkv", true) -> "video/x-matroska"
            nameFile.endsWith(".mp3", true) -> "audio/mpeg"
            nameFile.endsWith(".pdf", true) -> "application/pdf"
            nameFile.endsWith(".txt", true) -> "text/plain"
            nameFile.endsWith(".html", true) -> "text/html"
            nameFile.endsWith(
                ".pptx",
                true
            ) -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"

            nameFile.endsWith(".doc", true) -> "application/msword"
            nameFile.endsWith(
                ".docx",
                true
            ) -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            nameFile.endsWith(".xls", true) -> "application/vnd.ms-excel"
            nameFile.endsWith(".gif", true) -> "image/gif"
            nameFile.endsWith(".website", true) -> "application/json"
            nameFile.endsWith(".date", true) -> "application/octet-stream"
            nameFile.endsWith(".clock", true) -> "application/octet-stream"
            nameFile.endsWith(".ppt", true) -> "application/vnd.ms-powerpoint"
            nameFile.endsWith(".zip", true) -> "application/zip"
            nameFile.endsWith(".mpeg", true) -> "video/mpeg"
            nameFile.endsWith(".avi", true) -> "application/x-troff-msvideo"
            nameFile.endsWith(".webm", true) -> "video/webm"
            nameFile.endsWith(".mov", true) -> "video/quicktime"
            nameFile.endsWith(".movie", true) -> "video/x-sgi-movie"
            nameFile.endsWith(".ogv", true) -> "video/ogg"
            nameFile.endsWith(".mpg", true) -> "video/mpeg"
            else -> "application/octet-stream"
        }

        contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, nameFile)
        contentValues.put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
        contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, directory)

        val uri: Uri? = when {
            mimeType.startsWith("image/") -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    resolver.insert(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                        contentValues
                    )
                } else {
                    resolver.insert(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        contentValues
                    )
                }
            }

            mimeType.startsWith("video/") -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    resolver.insert(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                        contentValues
                    )
                } else {
                    resolver.insert(
                        MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                        contentValues
                    )
                }
            }

            mimeType.startsWith("audio/") -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    resolver.insert(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                        contentValues
                    )
                } else {
                    resolver.insert(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                        contentValues
                    )
                }
            }

            else -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    resolver.insert(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                        contentValues
                    )
                } else {
                    resolver.insert(
                        MediaStore.Files.getContentUri("external"), // MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL // "external")
                        contentValues
                    )
                }
            }
        }

        if (uri == null) {
            Log.e("DownloadFileContent", "Failed to create Uri for $nameFile")
            return
        }

        uri.let {
            val client = OkHttpClient.Builder()
                .retryOnConnectionFailure(true)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()
            val request = Request.Builder()
                .url(urlDownload)
                .build()

            withContext(Dispatchers.IO) {
                try {
                    client.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) {
                            Log.e("DownloadFileContent", "Failed to download $nameFile")
                            return@withContext
                        }
                        response.body?.byteStream()?.use { inputStream ->
                            resolver.openOutputStream(it)?.use { outputStream ->
                                inputStream.copyTo(outputStream)
                            }
                        }
                    }

                    withContext(Dispatchers.Main) {
                        onFinish("Download Selesai di path: $directory/$nameFile")
                    }
                } catch (e: FileNotFoundException) {
                    e.printStackTrace()
                    Log.e("ApiClient", "Error FileNotFoundException: $e")
                } catch (e: Exception) {
                    e.printStackTrace()
                    Log.e("ApiClient", "Error Exception: $e")
                }
            }
        }
    }
}