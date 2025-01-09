package com.sentuh.dsv2.presenter.utils

import android.util.Log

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
}