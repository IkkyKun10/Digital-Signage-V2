package com.sentuh.dsv2.presenter.utils

import android.util.Log
import org.json.JSONObject
import java.io.File

object AppUtils {

    @Synchronized
    fun shellCommand(command: String) {
        try {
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

    const val spaceEmptyText = "                                                                                                            "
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