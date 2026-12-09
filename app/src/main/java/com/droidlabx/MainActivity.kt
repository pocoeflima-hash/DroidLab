
package com.droidlabx

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.graphics.Color
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit

class MainActivity : Activity() {

    private lateinit var output: TextView
    private lateinit var rootStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 32, 24, 24)
            setBackgroundColor(Color.rgb(13, 18, 28))
        }

        val title = TextView(this).apply {
            text = "DroidLab X"
            textSize = 28f
            setTextColor(Color.WHITE)
        }

        val subtitle = TextView(this).apply {
            text = "SYSTEM INSPECTOR • PHASE 01"
            textSize = 12f
            setTextColor(Color.rgb(100, 190, 220))
            setPadding(0, 6, 0, 24)
        }

        rootStatus = TextView(this).apply {
            textSize = 16f
            setTextColor(Color.rgb(120, 220, 160))
            setPadding(0, 0, 0, 18)
        }

        output = TextView(this).apply {
            textSize = 13f
            setTextColor(Color.rgb(220, 228, 240))
            setTextIsSelectable(true)
        }

        val refresh = Button(this).apply {
            text = "SCAN SYSTEM"
            setOnClickListener { scanSystem() }
        }

        page.addView(title)
        page.addView(subtitle)
        page.addView(rootStatus)
        page.addView(refresh)

        page.addView(TextView(this).apply {
            text = "DEVICE REPORT"
            textSize = 12f
            setTextColor(Color.rgb(100, 190, 220))
            setPadding(0, 22, 0, 10)
        })

        val scroll = ScrollView(this).apply {
            addView(output)
        }

        page.addView(
            scroll,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(page)
        scanSystem()
    }

    private fun scanSystem() {
        output.text = buildString {
            appendLine("MODEL       : ${Build.MANUFACTURER} ${Build.MODEL}")
            appendLine("DEVICE      : ${Build.DEVICE}")
            appendLine("PRODUCT     : ${Build.PRODUCT}")
            appendLine("ANDROID     : ${Build.VERSION.RELEASE}")
            appendLine("SDK         : ${Build.VERSION.SDK_INT}")
            appendLine("BUILD       : ${Build.DISPLAY}")
            appendLine("FINGERPRINT : ${Build.FINGERPRINT}")
            appendLine()
            appendLine("ROOT CHECK")
            appendLine("Checking root access...")
        }

        rootStatus.text = "Checking root access..."

        Thread {
            val result = runRootCheck()

            runOnUiThread {
                rootStatus.text = if (result.first) {
                    "● ROOT ACCESS GRANTED"
                } else {
                    "● ROOT NOT AVAILABLE"
                }

                output.append("\n${result.second}")
            }
        }.start()
    }

    private fun runRootCheck(): Pair<Boolean, String> {
        return try {
            val process = ProcessBuilder("su", "-c", "id")
                .redirectErrorStream(true)
                .start()

            val finished = process.waitFor(5, TimeUnit.SECONDS)

            if (!finished) {
                process.destroyForcibly()
                return false to "Root check timed out."
            }

            val result = BufferedReader(
                InputStreamReader(process.inputStream)
            ).use {
                it.readText().trim()
            }

            val granted =
                process.exitValue() == 0 &&
                result.contains("uid=0")

            val ksuHint = listOf(
                "/data/adb/ksu",
                "/data/adb/ksud",
                "/data/adb/ksu/bin"
            ).any {
                java.io.File(it).exists()
            }

            val details = buildString {
                appendLine("su result : $result")
                appendLine(
                    "KernelSU paths : ${
                        if (ksuHint) "Found" else "Not confirmed"
                    }"
                )
                appendLine()
                appendLine("DroidLab X System Inspector")
                appendLine("Phase 01")
            }

            granted to details

        } catch (e: Exception) {
            false to "Root check error: ${e.message}"
        }
    }
}
