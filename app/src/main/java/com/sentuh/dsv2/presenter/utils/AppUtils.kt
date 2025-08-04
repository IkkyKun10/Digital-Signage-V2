package com.sentuh.dsv2.presenter.utils

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.Image
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Handler
import android.util.DisplayMetrics
import android.util.Log
import android.view.View
import android.view.WindowManager
import com.sentuh.dsv2.data.utils.FileUtils
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import androidx.core.graphics.createBitmap
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

object AppUtils {

    @Synchronized
    fun shellCommand(command: String) {
        try {
//            command = "reboot -p" // Example command, replace with actual command as needed
            val proc = Runtime.getRuntime().exec(arrayOf("su", "-c", command))
            val test = proc.waitFor() // Error is here.

            if (proc.exitValue() == 0) {
                Log.d(AppUtils::class.java.simpleName, "command $command success")
            } else {
                // Fail
                throw Exception("Command failed")
            }
        } catch (ex: Exception) {
            Log.e(AppUtils::class.java.simpleName, "Sentuh Error :" + ex.message)
        }
    }

    fun disableUSBPort() {
        shellCommand("setprop persist.sys.usb.config none")
    }

    fun enableUSBPort() {
        shellCommand("setprop persist.sys.usb.config mtp,ptp,adb")
    }

    const val spaceEmptyText =
        "                                                                                                            "

    fun isResourceEmptyOrElse(): Boolean {
        val myFile = File(FileUtils.dirResource)
        return !myFile.exists() || myFile.listFiles()?.isEmpty() == true
    }

    /**
     * Takes a screenshot of the specified view and saves it to the specified path
     * @param view The view to capture
     * @return true if screenshot was successful, false otherwise
     */
    fun takeScreenshot(view: View): Boolean {
        try {
            // Create directory if it doesn't exist
            val screenshotDir = File(FileUtils.dirSentuhOsFolder + File.separator + "ScreenShoot")
            if (!screenshotDir.exists()) {
                screenshotDir.mkdirs()
            }

            // Path for the screenshot
            val screenshotPath = screenshotDir.absolutePath + File.separator + "device_screen.jpg"

            // Create bitmap from view
            view.isDrawingCacheEnabled = true
            view.buildDrawingCache(true)
            val bitmap = Bitmap.createBitmap(view.drawingCache)
            view.isDrawingCacheEnabled = false

            // Save bitmap to file
            val outputStream = FileOutputStream(screenshotPath)
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
            outputStream.flush()
            outputStream.close()

            Log.d(AppUtils::class.java.simpleName, "Screenshot saved to: $screenshotPath")
            return true
        } catch (e: Exception) {
            Log.e(AppUtils::class.java.simpleName, "Error taking screenshot: ${e.message}")
            return false
        }
    }

    /**
     * Takes a screenshot of the entire screen and saves it to the specified path
     * Note: This requires permission handling in the Activity that calls this method.
     * The Activity must request screen capture permission using:
     *
     * val projectionManager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
     * startActivityForResult(projectionManager.createScreenCaptureIntent(), REQUEST_CODE)
     *
     * Then in onActivityResult, pass the data to this method.
     *
     * @param activity The activity context
     * @param resultCode The result code from onActivityResult
     * @param data The intent data from onActivityResult
     * @return true if screenshot was successful, false otherwise
     */

    /**
     * Takes a screenshot using shell commands (requires root)
     * This is the simplest method but requires root access
     * @return true if screenshot was successful, false otherwise
     */
    fun takeScreenshotWithRoot(): Boolean {
        try {
            // Create directory if it doesn't exist
            val screenshotDir = File(FileUtils.dirScreenShoot)
            if (!screenshotDir.exists()) {
                screenshotDir.mkdirs()
            }

            // Path for the screenshot
            val screenshotPath = screenshotDir.absolutePath + File.separator + "device_screen.jpg"

            // Use shell command to take screenshot
            val command = "screencap -p $screenshotPath"
            shellCommand(command)

            // Check if file was created
            val file = File(screenshotPath)
            if (file.exists() && file.length() > 0) {
                Log.d(AppUtils::class.java.simpleName, "Root screenshot saved to: $screenshotPath")
                return true
            } else {
                Log.e(AppUtils::class.java.simpleName, "Failed to create screenshot file")
                return false
            }
        } catch (e: Exception) {
            Log.e(AppUtils::class.java.simpleName, "Error taking root screenshot: ${e.message}")
            return false
        }
    }

    fun takeScreenshotOfScreen(activity: Activity, resultCode: Int, data: Intent): Boolean {
        try {
            // Create directory if it doesn't exist
            val screenshotDir = File(FileUtils.dirSentuhOsFolder + File.separator + "ScreenShoot")
            if (!screenshotDir.exists()) {
                screenshotDir.mkdirs()
            }

            // Path for the screenshot
            val screenshotPath = screenshotDir.absolutePath + File.separator + "device_screen.jpg"

            // Get display metrics
            val metrics = DisplayMetrics()
            activity.windowManager.defaultDisplay.getMetrics(metrics)
            val width = metrics.widthPixels
            val height = metrics.heightPixels
            val density = metrics.densityDpi

            // Create image reader
            val imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)

            // Get media projection
            val projectionManager =
                activity.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            val mediaProjection = projectionManager.getMediaProjection(resultCode, data)

            // Create virtual display
            val virtualDisplay = mediaProjection.createVirtualDisplay(
                "ScreenCapture",
                width, height, density,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                imageReader.surface, null, null
            )

            // Capture image
            val image = imageReader.acquireLatestImage()
            if (image != null) {
                val planes = image.planes
                val buffer = planes[0].buffer
                val pixelStride = planes[0].pixelStride
                val rowStride = planes[0].rowStride
                val rowPadding = rowStride - pixelStride * width

                // Create bitmap
                val bitmap = createBitmap(width + rowPadding / pixelStride, height)
                bitmap.copyPixelsFromBuffer(buffer)

                // Save bitmap to file
                val outputStream = FileOutputStream(screenshotPath)
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
                outputStream.flush()
                outputStream.close()

                // Release resources
                image.close()
                virtualDisplay.release()
                mediaProjection.stop()

                Log.d(AppUtils::class.java.simpleName, "Screen screenshot saved to: $screenshotPath")
                return true
            } else {
                Log.e(AppUtils::class.java.simpleName, "Failed to acquire screen image")
                return false
            }
        } catch (e: Exception) {
            Log.e(AppUtils::class.java.simpleName, "Error taking screen screenshot: ${e.message}")
            return false
        }
    }

    fun parseDateTime(dateTime: String): LocalDateTime {
        return try {
            val dateTimeFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            val parseTime = LocalDateTime.parse(dateTime, dateTimeFormat)
            parseTime
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e(AppUtils::class.java.simpleName, "Error parsing date time: ${e.message}")
            LocalDateTime.now() // Return current time if parsing fails
        }
    }

    fun parseDate(date: String): LocalDate {
        return try {
            val dateFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            val parseDate = LocalDate.parse(date, dateFormat)
            parseDate
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e(AppUtils::class.java.simpleName, "Error parsing date time: ${e.message}")
            LocalDate.now() // Return current date if parsing fails
        }
    }

    fun parseTime(time: String) : LocalTime {
        return try {
            val timeFormat = DateTimeFormatter.ofPattern("HH:mm:ss")
            val parseTime = LocalTime.parse(time, timeFormat)
            parseTime
        } catch (e: Exception) {
            e.printStackTrace()
            Log.e(AppUtils::class.java.simpleName, "Error parsing date time: ${e.message}")
            LocalTime.now() // Return current time if parsing fails
        }
    }
}

fun extractUrlFromJsonFile(file: File): String? {
    return try {
        val json = file.readText()
        val jsonObject = JSONObject(json)
        jsonObject.optString("url", "null")
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
