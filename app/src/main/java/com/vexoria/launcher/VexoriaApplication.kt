package com.vexoria.launcher

import android.app.Application
import android.util.Log
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter

/**
 * Startup crash diagnostics for VexoriaLauncher.
 */
class VexoriaApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            runCatching {
                val stackTrace = StringWriter().also { writer ->
                    throwable.printStackTrace(PrintWriter(writer))
                }.toString()

                File(filesDir, "last-crash.txt").writeText(
                    buildString {
                        appendLine("VexoriaLauncher crash report")
                        appendLine("Thread: ${thread.name}")
                        appendLine("Android: ${android.os.Build.VERSION.RELEASE}")
                        appendLine("Device: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}")
                        appendLine()
                        append(stackTrace)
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
