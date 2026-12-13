// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.reseam.youtube.core

import android.app.Activity
import android.app.AlertDialog
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Shared dark/light-adaptive Material-like dialog components for account & token settings.
 */
class AccountDialogTheme(val activity: Activity) {
    val isDark: Boolean =
        (activity.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

    val bgCard: Int = if (isDark) Color.parseColor("#1E1F22") else Color.parseColor("#FFFFFF")
    val bgInput: Int = if (isDark) Color.parseColor("#2B2D31") else Color.parseColor("#F2F3F5")
    val strokeColor: Int = if (isDark) Color.parseColor("#3F4147") else Color.parseColor("#D0D5DD")
    val textPrimary: Int = if (isDark) Color.parseColor("#F2F3F5") else Color.parseColor("#111827")
    val textSecondary: Int = if (isDark) Color.parseColor("#B5BAC1") else Color.parseColor("#4B5563")
    val successColor: Int = Color.parseColor("#22C55E")
    val errorColor: Int = Color.parseColor("#EF4444")

    fun dp(v: Int): Int = (v * activity.resources.displayMetrics.density).toInt()

    fun container(): LinearLayout = LinearLayout(activity).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20), dp(14), dp(20), dp(8))
    }

    fun subtitle(text: String, bottomDp: Int = 12): TextView = TextView(activity).apply {
        this.text = text
        setTextColor(textSecondary)
        textSize = 13f
        setPadding(0, 0, 0, dp(bottomDp))
    }

    fun statusLabel(): TextView = TextView(activity).apply {
        textSize = 12.5f
        setTextColor(textSecondary)
        setPadding(dp(4), dp(10), dp(4), 0)
    }

    fun input(hintText: String, type: Int): EditText = EditText(activity).apply {
        hint = hintText
        inputType = type
        setTextColor(textPrimary)
        setHintTextColor(textSecondary)
        textSize = 14f
        setPadding(dp(14), dp(12), dp(14), dp(12))
        background = GradientDrawable().apply {
            setColor(bgInput)
            cornerRadius = dp(12).toFloat()
            setStroke(dp(1), strokeColor)
        }
    }

    /** Creates an EditText paired with a Show/Hide password visibility toggle. */
    fun secretInputRow(hintText: String, topMarginDp: Int = 0): Pair<LinearLayout, EditText> {
        val row = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            if (topMarginDp > 0) {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                ).apply { topMargin = dp(topMarginDp) }
            }
        }
        val field = input(
            hintText,
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD,
        ).apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        var visible = false
        val toggle = Button(activity).apply {
            text = "Show"
            isAllCaps = false
            textSize = 12f
            setTextColor(textSecondary)
            background = null
            setPadding(dp(10), 0, dp(4), 0)
            setOnClickListener {
                visible = !visible
                field.inputType = if (visible) {
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                } else {
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                }
                field.setSelection(field.text?.length ?: 0)
                text = if (visible) "Hide" else "Show"
            }
        }
        row.addView(field)
        row.addView(toggle)
        return row to field
    }

    fun primaryButton(label: String, accentColor: Int): Button = Button(activity).apply {
        text = label
        isAllCaps = false
        setTextColor(Color.WHITE)
        background = GradientDrawable().apply {
            setColor(accentColor)
            cornerRadius = dp(12).toFloat()
        }
    }

    fun secondaryButton(label: String): Button = Button(activity).apply {
        text = label
        isAllCaps = false
        setTextColor(textPrimary)
        background = GradientDrawable().apply {
            setColor(bgInput)
            cornerRadius = dp(12).toFloat()
            setStroke(dp(1), strokeColor)
        }
    }

    fun applyCardBackground(dialog: AlertDialog): AlertDialog = dialog.apply {
        window?.setBackgroundDrawable(
            GradientDrawable().apply {
                setColor(bgCard)
                cornerRadius = dp(20).toFloat()
            },
        )
    }

    fun showSignedInDialog(
        title: String,
        username: String,
        description: String,
        onSignOut: () -> Unit,
    ) {
        val body = container().apply {
            addView(TextView(activity).apply {
                text = "✓ Logged in as $username"
                setTextColor(successColor)
                textSize = 15f
            })
            addView(TextView(activity).apply {
                text = description
                setTextColor(textSecondary)
                textSize = 13f
                setPadding(0, dp(6), 0, 0)
            })
        }
        applyCardBackground(
            AlertDialog.Builder(activity)
                .setTitle(title)
                .setView(body)
                .setPositiveButton("Sign out") { _, _ -> onSignOut() }
                .setNegativeButton("Close", null)
                .create(),
        ).show()
    }
}

fun LinearLayout.LayoutParams.withTopMargin(dpPx: Int): LinearLayout.LayoutParams = apply {
    topMargin = dpPx
}

fun View.matchParentWidth(topMarginPx: Int = 0): View = apply {
    layoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT,
    ).withTopMargin(topMarginPx)
}
