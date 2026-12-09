package com.onedesktop

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kotlin.math.max

class MainActivity : Activity() {
    private lateinit var desktop: FrameLayout
    private lateinit var taskbar: LinearLayout
    private val windows = linkedMapOf<Int, View>()
    private var nextId = 1
    private val navy = Color.rgb(14, 23, 40)
    private val surface = Color.rgb(29, 43, 65)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        window.statusBarColor = navy
        window.navigationBarColor = Color.rgb(8, 13, 23)
        buildDesktop()
    }

    private fun buildDesktop() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(6), dp(6), dp(6), dp(4))
            setBackgroundColor(navy)
        }
        desktop = FrameLayout(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(31, 62, 105), Color.rgb(12, 24, 43), Color.rgb(42, 52, 82))
            )
        }
        root.addView(desktop, LinearLayout.LayoutParams(-1, 0, 1f))

        taskbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(3), dp(8), dp(3))
            background = rounded(Color.rgb(8, 14, 25), 16)
        }
        val start = TextView(this).apply {
            text = "⊞"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setOnClickListener { showStartMenu() }
        }
        taskbar.addView(start, LinearLayout.LayoutParams(dp(52), dp(44)))
        taskbar.addView(TextView(this).apply {
            text = "One Desktop"
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(dp(8), 0, dp(12), 0)
        })
        taskbar.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        taskbar.addView(TextView(this).apply {
            text = "●  Wi-Fi     ▰  Battery"
            textSize = 12f
            setTextColor(Color.WHITE)
            setPadding(dp(8), 0, dp(8), 0)
        })
        root.addView(taskbar, LinearLayout.LayoutParams(-1, dp(52)))
        setContentView(root)

        addShortcut("📁\nФайлы", 18, 22) { openFiles() }
        addShortcut("▦\nПриложения", 18, 108) { showStartMenu() }
        addShortcut("⚙\nНастройки", 18, 194) { openSettings() }
        openFiles()
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun addShortcut(label: String, x: Int, y: Int, action: () -> Unit) {
        val shortcut = TextView(this).apply {
            text = label
            gravity = Gravity.CENTER
            textSize = 13f
            setTextColor(Color.WHITE)
            setPadding(dp(4), dp(4), dp(4), dp(4))
            setOnClickListener { action() }
        }
        desktop.addView(shortcut, FrameLayout.LayoutParams(dp(100), dp(72)).apply {
            leftMargin = dp(x)
            topMargin = dp(y)
        })
    }

    private fun showStartMenu() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        content.addView(menuButton("Файловый менеджер") { openFiles() })
        content.addView(menuButton("Все приложения") { openInstalledApps() })
        content.addView(menuButton("Настройки") { openSettings() })
        showWindow("Пуск", content, 360, 260)
    }

    private fun openFiles() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        content.addView(TextView(this).apply {
            text = "Открывайте документы и файлы через системный выбор Android."
            textSize = 14f
            setTextColor(Color.WHITE)
        })
        content.addView(menuButton("Открыть файлы") {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
            }
            try { startActivity(intent) } catch (_: Exception) { }
        })
        showWindow("Файлы", content, 440, 270)
    }

    private fun openSettings() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        content.addView(TextView(this).apply {
            text = "One Desktop — мобильная desktop-среда. Окна приложений внутри рабочего пространства можно перемещать, сворачивать и разворачивать."
            textSize = 14f
            setTextColor(Color.WHITE)
        })
        content.addView(menuButton("Системные настройки Android") {
            try { startActivity(Intent(android.provider.Settings.ACTION_SETTINGS)) } catch (_: Exception) { }
        })
        showWindow("Настройки", content, 440, 290)
    }

    private fun openInstalledApps() {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps = packageManager.queryIntentActivities(intent, 0)
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(8), dp(8), dp(8))
        }
        apps.forEach { info ->
            val appName = info.loadLabel(packageManager).toString()
            list.addView(menuButton(appName) {
                val launch = packageManager.getLaunchIntentForPackage(info.activityInfo.packageName)
                if (launch != null) {
                    try { startActivity(launch) } catch (_: Exception) { }
                }
            })
        }
        val scroll = ScrollView(this).apply { addView(list) }
        showWindow("Приложения", scroll, 430, 430)
    }

    private fun menuButton(label: String, action: () -> Unit): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 13f
            setTextColor(Color.WHITE)
            background = rounded(surface, 10)
            setOnClickListener { action() }
            layoutParams = LinearLayout.LayoutParams(-1, dp(46)).apply {
                bottomMargin = dp(5)
            }
        }
    }

    private fun showWindow(title: String, content: View, widthDp: Int, heightDp: Int) {
        val id = nextId++
        val shell = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(Color.rgb(23, 34, 52), 12)
            elevation = dp(12).toFloat()
        }
        val titleBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), 0, dp(5), 0)
            background = rounded(Color.rgb(39, 57, 84), 12)
        }
        titleBar.addView(TextView(this).apply {
            text = title
            textSize = 14f
            setTextColor(Color.WHITE)
        }, LinearLayout.LayoutParams(0, dp(42), 1f))
        titleBar.addView(titleButton("—") { shell.visibility = View.GONE })
        titleBar.addView(titleButton("□") {
            val lp = shell.layoutParams as FrameLayout.LayoutParams
            if (lp.width == -1 && lp.height == -1) {
                lp.width = dp(widthDp)
                lp.height = dp(heightDp)
                lp.leftMargin = dp(130)
                lp.topMargin = dp(45)
            } else {
                lp.width = -1
                lp.height = -1
                lp.leftMargin = 0
                lp.topMargin = 0
            }
            shell.layoutParams = lp
        })
        titleBar.addView(titleButton("×") {
            desktop.removeView(shell)
            windows.remove(id)
        })
        shell.addView(titleBar)
        shell.addView(content, LinearLayout.LayoutParams(-1, 0, 1f))

        val offset = windows.size % 5
        desktop.addView(shell, FrameLayout.LayoutParams(dp(widthDp), dp(heightDp)).apply {
            leftMargin = dp(125 + offset * 28)
            topMargin = dp(42 + offset * 24)
        })
        windows[id] = shell
        enableDragging(titleBar, shell)
        addTaskButton(id, title)
        shell.bringToFront()
        taskbar.bringToFront()
    }

    private fun titleButton(label: String, action: () -> Unit) = TextView(this).apply {
        text = label
        gravity = Gravity.CENTER
        textSize = 18f
        setTextColor(Color.WHITE)
        layoutParams = LinearLayout.LayoutParams(dp(38), dp(38))
        setOnClickListener { action() }
    }

    private fun addTaskButton(id: Int, title: String) {
        val button = TextView(this).apply {
            text = title
            gravity = Gravity.CENTER
            textSize = 11f
            setTextColor(Color.WHITE)
            setPadding(dp(8), 0, dp(8), 0)
            background = rounded(Color.rgb(35, 49, 72), 8)
            setOnClickListener {
                windows[id]?.let {
                    it.visibility = View.VISIBLE
                    it.bringToFront()
                    taskbar.bringToFront()
                }
            }
        }
        taskbar.addView(button, max(2, taskbar.childCount - 1), LinearLayout.LayoutParams(dp(92), dp(38)))
    }

    private fun enableDragging(handle: View, target: View) {
        var downX = 0f
        var downY = 0f
        var startLeft = 0
        var startTop = 0
        handle.setOnTouchListener { _, event ->
            val lp = target.layoutParams as FrameLayout.LayoutParams
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX
                    downY = event.rawY
                    startLeft = lp.leftMargin
                    startTop = lp.topMargin
                    target.bringToFront()
                    taskbar.bringToFront()
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    lp.leftMargin = max(0, startLeft + (event.rawX - downX).toInt())
                    lp.topMargin = max(0, startTop + (event.rawY - downY).toInt())
                    target.layoutParams = lp
                    true
                }
                MotionEvent.ACTION_UP -> true
                else -> false
            }
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
