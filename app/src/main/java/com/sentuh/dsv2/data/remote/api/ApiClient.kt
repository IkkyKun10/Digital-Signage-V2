package com.sentuh.dsv2.data.remote.api

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import com.sentuh.dsv2.data.remote.payload.LoginPayload
import com.sentuh.dsv2.data.remote.payload.RegisterPayload
import com.sentuh.dsv2.data.utils.FileUtils
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.headers
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import java.net.URL

/**
 * @author riezky maisyar
 */

class ApiClient(
    private val httpClient: HttpClient
) {
    suspend fun getContentMedia(hostUrl: String, idContent: String, idDevice: String) : HttpResponse {
        return httpClient.get("$hostUrl/api/template/layout/$idContent/$idDevice/false/view")
    }

    suspend fun login(
        hostUrl: String,
        loginPayload: LoginPayload
    ) : HttpResponse {
        return httpClient.post(hostUrl + ApiEndPoint.API_LOGIN) {
            contentType(ContentType.Application.Json)
            setBody(loginPayload) // or u can use mapOf("username" to username, "password" to password)
        }
    }

    suspend fun registerDevice(
        registerPayload: RegisterPayload,
        hostUrl: String,
        token: String
    ) : HttpResponse {
        return httpClient.post(hostUrl + ApiEndPoint.API_REGISTER_DEVICE) {
            header("Authorization", "Bearer $token")
            contentType(ContentType.Application.Json)
            setBody(registerPayload)
        }
    }

    fun downloadVideo(
        urlDownload: String,
        nameFile: String = "test.mp4",
        context: Context,
        onFinish: (filePath: String) -> Unit
    ) {
        val resolver = context.contentResolver
        val contentValues = ContentValues()
        val directory = FileUtils.directory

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
        nameFile: String = "test.jpg",
        context: Context,
        onFinish: (filePath: String) -> Unit
    ) {
        val resolver = context.contentResolver
        val contentValues = ContentValues()
        val directory = FileUtils.directory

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

        contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, nameFile)
        contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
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
}