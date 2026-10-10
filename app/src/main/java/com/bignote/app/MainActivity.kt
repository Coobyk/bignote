package com.bignote.app

import android.os.Bundle
import android.view.Gravity
import android.view.WindowManager
import android.widget.EditText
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

        editor = EditText(this).apply {
            textSize = 36f
            setPadding(48, 48, 48, 48)
            gravity = Gravity.TOP or Gravity.START
            isVerticalScrollBarEnabled = true
            background = null
            setLineSpacing(0f, 1.2f)
            hint = "Write it down…"
        }

        setContentView(editor)

        val surface = MaterialColors.getColor(editor, com.google.android.material.R.attr.colorSurface)
        val onSurface = MaterialColors.getColor(editor, com.google.android.material.R.attr.colorOnSurface)
        val onSurfaceVariant = MaterialColors.getColor(editor, com.google.android.material.R.attr.colorOnSurfaceVariant)

        editor.setBackgroundColor(surface)
        editor.setTextColor(onSurface)
        editor.setHintTextColor(onSurfaceVariant)
        window.decorView.setBackgroundColor(surface)

        val prefs = getSharedPreferences("bignote", MODE_PRIVATE)
        editor.setText(prefs.getString("text", ""))

        ViewCompat.setOnApplyWindowInsetsListener(editor) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(top = 48 + bars.top, bottom = 48 + bars.bottom)
            insets
        }

        editor.post {
            editor.requestFocus()
            editor.setSelection(editor.text.length)
        }

        editor.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                prefs.edit().putString("text", s?.toString() ?: "").apply()
            }
        })
    }
}
