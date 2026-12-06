package com.fiqihquest.app.ui

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.core.content.ContextCompat
import com.fiqihquest.app.R

/** Tambah child ke LinearLayout dengan margin (dalam dp). */
fun LinearLayout.add(
    v: View,
    top: Int = 0,
    start: Int = 0,
    width: Int = ViewGroup.LayoutParams.MATCH_PARENT,
    height: Int = ViewGroup.LayoutParams.WRAP_CONTENT,
    weight: Float = 0f
): View {
    val p = LinearLayout.LayoutParams(width, height, weight)
    p.topMargin = Kit.dp(context, top)
    p.marginStart = Kit.dp(context, start)
    addView(v, p)
    return v
}

enum class Btn { PRIMARY, OUTLINE, DARK, DISABLED }

/** Kumpulan pembuat komponen UI (card, tombol, teks) mengikuti design system Fiqih Quest. */
object Kit {
    fun dp(c: Context, v: Int): Int = (v * c.resources.displayMetrics.density + 0.5f).toInt()
    fun col(c: Context, @ColorRes id: Int): Int = ContextCompat.getColor(c, id)

    fun shape(c: Context, @ColorRes fill: Int, radius: Int = 16, @ColorRes stroke: Int? = R.color.fq_border): GradientDrawable =
        GradientDrawable().apply {
            setColor(col(c, fill))
            cornerRadius = dp(c, radius).toFloat()
            if (stroke != null) setStroke(dp(c, 1), col(c, stroke))
        }

    fun clickable(c: Context, content: Drawable, radius: Int): Drawable {
        val mask = GradientDrawable().apply {
            setColor(0xFF000000.toInt())
            cornerRadius = dp(c, radius).toFloat()
        }
        return RippleDrawable(ColorStateList.valueOf(col(c, R.color.fq_ripple)), content, mask)
    }

    fun text(
        c: Context, s: CharSequence, size: Float = 14f, bold: Boolean = false,
        @ColorRes color: Int = R.color.fq_text, gravity: Int = Gravity.START
    ): TextView = TextView(c).apply {
        text = s
        textSize = size
        setTextColor(col(c, color))
        this.gravity = gravity
        typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
        setLineSpacing(0f, 1.15f)
    }

    fun h1(c: Context, s: String) = text(c, s, 24f, true)
    fun h2(c: Context, s: String) = text(c, s, 18f, true)
    fun muted(c: Context, s: String, size: Float = 13f) = text(c, s, size, false, R.color.fq_muted)

    fun card(
        c: Context,
        @ColorRes fill: Int = R.color.fq_surface,
        radius: Int = 16,
        pad: Int = 16,
        @ColorRes stroke: Int? = R.color.fq_border,
        onClick: (() -> Unit)? = null
    ): LinearLayout = LinearLayout(c).apply {
        orientation = LinearLayout.VERTICAL
        val p = dp(c, pad)
        setPadding(p, p, p, p)
        val bg = shape(c, fill, radius, stroke)
        if (onClick != null) {
            background = clickable(c, bg, radius)
            isClickable = true
            setOnClickListener { onClick() }
        } else {
            background = bg
        }
    }

    fun button(c: Context, label: String, style: Btn = Btn.PRIMARY, onClick: () -> Unit = {}): TextView {
        val fill: Int
        val txt: Int
        val stroke: Int?
        when (style) {
            Btn.PRIMARY -> { fill = R.color.fq_button; txt = R.color.fq_on_button; stroke = null }
            Btn.OUTLINE -> { fill = R.color.fq_surface; txt = R.color.fq_button; stroke = R.color.fq_button }
            Btn.DARK -> { fill = R.color.fq_hero; txt = R.color.fq_on_hero; stroke = null }
            Btn.DISABLED -> { fill = R.color.fq_disabled_bg; txt = R.color.fq_disabled_text; stroke = null }
        }
        return TextView(c).apply {
            text = label
            textSize = 15f
            setTextColor(col(c, txt))
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            minHeight = dp(c, 48)
            setPadding(dp(c, 16), dp(c, 8), dp(c, 16), dp(c, 8))
            val bg = shape(c, fill, 14, stroke)
            if (style == Btn.DISABLED) {
                background = bg
            } else {
                background = clickable(c, bg, 14)
                isClickable = true
                setOnClickListener { onClick() }
            }
        }
    }

    fun chip(c: Context, label: String, selected: Boolean, onClick: () -> Unit): TextView =
        TextView(c).apply {
            text = label
            textSize = 14f
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif", if (selected) Typeface.BOLD else Typeface.NORMAL)
            setTextColor(col(c, if (selected) R.color.fq_button else R.color.fq_text))
            val bg = if (selected) shape(c, R.color.fq_tile_teal, 14, R.color.fq_button)
            else shape(c, R.color.fq_surface, 14, R.color.fq_border)
            background = clickable(c, bg, 14)
            isClickable = true
            setOnClickListener { onClick() }
        }

    fun progress(c: Context, percent: Int, @ColorRes fill: Int = R.color.fq_primary): View {
        val p = percent.coerceIn(0, 100)
        return LinearLayout(c).apply {
            orientation = LinearLayout.HORIZONTAL
            weightSum = 100f
            background = shape(c, R.color.fq_track, 6, null)
            addView(View(c).apply { background = shape(c, fill, 6, null) }, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, p.toFloat()))
            addView(View(c), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, (100 - p).toFloat()))
        }
    }

    fun circle(c: Context, label: String, @ColorRes fill: Int, @ColorRes textColor: Int): TextView =
        text(c, label, 13f, true, textColor, Gravity.CENTER).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(col(c, fill))
            }
        }

    /** Kartu baris: [eyebrow] judul + subjudul di kiri, penanda di kanan. */
    fun rowCard(
        c: Context, title: String, subtitle: String? = null, eyebrow: String? = null,
        trailing: String = "›", @ColorRes trailingColor: Int = R.color.fq_button, onClick: () -> Unit
    ): LinearLayout {
        val box = card(c, onClick = onClick)
        box.orientation = LinearLayout.HORIZONTAL
        box.gravity = Gravity.CENTER_VERTICAL
        val column = LinearLayout(c).apply { orientation = LinearLayout.VERTICAL }
        if (eyebrow != null) column.add(text(c, eyebrow, 11f, true, R.color.fq_button))
        column.add(text(c, title, 15f, true), if (eyebrow != null) 2 else 0)
        if (subtitle != null) column.add(muted(c, subtitle, 12f), 2)
        box.add(column, width = 0, weight = 1f)
        box.add(text(c, trailing, 20f, true, trailingColor), start = 8, width = ViewGroup.LayoutParams.WRAP_CONTENT)
        return box
    }

    fun input(c: Context, hint: String): EditText = EditText(c).apply {
        this.hint = hint
        textSize = 15f
        setTextColor(col(c, R.color.fq_text))
        setHintTextColor(col(c, R.color.fq_muted))
        background = shape(c, R.color.fq_surface, 14, R.color.fq_border)
        setPadding(dp(c, 16), dp(c, 14), dp(c, 16), dp(c, 14))
        inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
        isSingleLine = true
    }
}
