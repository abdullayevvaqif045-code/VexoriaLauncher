package com.vexoria.launcher

import android.app.Application
import android.util.Log
import java.io.File

/**
 * Lightweight startup diagnostics, following the defensive initialization
 * approach used by KarabakhLauncher2 without importing its unrelated engine.
 */
class VexoriaApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                val report = File(filesDir, "last-crash.txt")
                report.writeText(
                    buildString {
                        appendLine("VexoriaLauncher crash report")
                        appendLine("Thread: ${thread.name}")
                        appendLine("Android: ${android.os.Build.VERSION.RELEASE}")
                        appendLine("Device: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}")
                        appendLine()
                        throwable.printStackTrace(java.io.PrintWriter(this))
                    }
                )
            }.onFailure {
                Log.e("VexoriaStartup", "Could not save crash report", it)
            }

            Log.e("VexoriaStartup", "Uncaught application error", throwable)
            previousHandler?.uncaughtException(thread, throwable)
        }
    }
}
