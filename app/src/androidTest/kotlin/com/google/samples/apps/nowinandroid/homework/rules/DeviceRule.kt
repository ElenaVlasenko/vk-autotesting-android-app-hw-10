package com.google.samples.apps.nowinandroid.homework.rules

import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.rules.TestWatcher
import org.junit.runner.Description

// The API 34 emulator uses the shell's shared directory, outside the app data cleared by Orchestrator.
class DeviceRule : TestWatcher() {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val device get() = UiDevice.getInstance(instrumentation)
    private lateinit var prefix: String

    override fun starting(description: Description) {
        val runId = InstrumentationRegistry.getArguments().getString("hwRunId", "manual")
        require(runId.matches(Regex("[a-zA-Z0-9_-]+")))
        val directory = "/sdcard/Download/hw10/$runId"
        device.executeShellCommand("mkdir -p $directory")
        prefix = "$directory/${description.methodName}-${System.currentTimeMillis()}"
        Log.i("HomeworkUI", "START $description")
    }

    fun backgroundAndResume() {
        val context = instrumentation.targetContext
        val app = By.pkg(context.packageName).depth(0)
        Log.i("HomeworkUI", "Press Home")
        check(device.pressHome())
        check(device.wait(Until.gone(app), 10_000)) { "App remained in foreground" }
        val intent = checkNotNull(context.packageManager.getLaunchIntentForPackage(context.packageName))
        Log.i("HomeworkUI", "Resume from launcher")
        context.startActivity(intent)
        check(device.wait(Until.hasObject(app), 10_000)) { "App did not return" }
    }

    fun screenshot() {
        device.executeShellCommand("screencap -p $prefix.png")
        val result = device.executeShellCommand("stat -c %s $prefix.png")
        check((result.trim().toLongOrNull() ?: 0L) > 0L) { "Screenshot failed: $result" }
    }

    override fun succeeded(description: Description) {
        Log.i("HomeworkUI", "PASS $description")
    }

    override fun failed(e: Throwable, description: Description) {
        Log.e("HomeworkUI", "FAIL $description", e)
        runCatching { screenshot() }.onFailure { e.addSuppressed(it) }
        runCatching {
            val pipes = instrumentation.uiAutomation.executeShellCommandRw("dd of=$prefix.xml")
            ParcelFileDescriptor.AutoCloseInputStream(pipes[0]).use { output ->
                ParcelFileDescriptor.AutoCloseOutputStream(pipes[1]).use { input ->
                    device.dumpWindowHierarchy(input)
                }
                output.readBytes()
            }
        }.onFailure { e.addSuppressed(it) }
    }
}
