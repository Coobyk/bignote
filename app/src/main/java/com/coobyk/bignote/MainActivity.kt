package com.coobyk.bignote

import android.os.Bundle
import android.view.Gravity
import android.view.WindowManager
import android.widget.EditText
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.google.android.material.color.DynamicColors
import com.google.android.material.color.MaterialColors

class MainActivity : ComponentActivity() {

    private lateinit var editor: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        DynamicColors.applyToActivityIfAvailable(this)
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE)

        val surface = MaterialColors.getColor(window.decorView, com.google.android.material.R.attr.colorSurface)
        val onSurface = MaterialColors.getColor(window.decorView, com.google.android.material.R.attr.colorOnSurface)
        val onSurfaceVariant = MaterialColors.getColor(window.decorView, com.google.android.material.R.attr.colorOnSurfaceVariant)

        val container = FrameLayout(this).apply {
            setBackgroundColor(surface)
            clipToPadding = false
            clipChildren = false
        }

        editor = EditText(this).apply {
            textSize = 36f
            gravity = Gravity.TOP or Gravity.START
            background = null
            isVerticalScrollBarEnabled = false
            setLineSpacing(0f, 1.2f)
            hint = "Write it down…"
            setTextColor(onSurface)
            setHintTextColor(onSurfaceVariant)
        }

        container.addView(editor, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        setContentView(container)

        ViewCompat.setOnApplyWindowInsetsListener(container) { view, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                        WindowInsetsCompat.Type.displayCutout()
            )
            view.updatePadding(
                left = 48,
                top = 48 + bars.top,
                right = 48,
                bottom = 48 + bars.bottom
            )
            insets
        }

        val prefs = getSharedPreferences("bignote", MODE_PRIVATE)
        editor.setText(prefs.getString("text", ""))

        editor.post {
            editor.requestFocus()
            editor.setSelection(editor.text.length)
        }

        editor.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                prefs.edit().putString("text", s?.toString() ?: "").apply()
                NoteWidget.updateAll(this@MainActivity)
            }
        })
    }
}
