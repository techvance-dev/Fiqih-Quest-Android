package com.fiqihquest.app.ui

import android.content.res.Configuration
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.fiqihquest.app.FiqihApp
import com.fiqihquest.app.MainActivity
import com.fiqihquest.app.R
import com.fiqihquest.app.app
import com.fiqihquest.app.applyTheme
import kotlinx.coroutines.launch

/**
 * Kerangka semua layar: header (kembali, FIQIH QUEST, tombol tema) + isi yang bisa di-scroll.
 * Subclass mengisi load() (ambil data) lalu build() (susun tampilan).
 */
abstract class ScreenFragment : Fragment() {
    protected open fun caption(): String = ""
    protected open val showBack: Boolean = true
    protected open val reloadOnResume: Boolean = true

    private var body: LinearLayout? = null
    private var built = false

    protected val nav: MainActivity get() = requireActivity() as MainActivity
    protected val app: FiqihApp get() = requireContext().app

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val c = requireContext()
        val root = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Kit.col(c, R.color.fq_background))
        }

        val header = LinearLayout(c).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(Kit.dp(c, 12), Kit.dp(c, 12), Kit.dp(c, 12), 0)
        }
        if (showBack) {
            val back = Kit.text(c, "‹", 30f, true, R.color.fq_text, Gravity.CENTER)
            back.setPadding(Kit.dp(c, 8), 0, Kit.dp(c, 12), Kit.dp(c, 4))
            back.isClickable = true
            back.setOnClickListener { nav.back() }
            header.add(back, width = ViewGroup.LayoutParams.WRAP_CONTENT)
        } else {
            header.add(View(c), width = Kit.dp(c, 8), height = 1)
        }
        header.add(Kit.text(c, "FIQIH QUEST", 16f, true), width = 0, weight = 1f)

        val night = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val toggle = Kit.text(c, if (night) "☀" else "☾", 22f, true, R.color.fq_text, Gravity.CENTER)
        toggle.setPadding(Kit.dp(c, 12), Kit.dp(c, 4), Kit.dp(c, 12), Kit.dp(c, 4))
        toggle.isClickable = true
        toggle.setOnClickListener {
            val next = if (night) "light" else "dark"
            app.prefs.theme = next
            applyTheme(next)
        }
        header.add(toggle, width = ViewGroup.LayoutParams.WRAP_CONTENT)
        root.addView(header, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))

        val scroll = ScrollView(c).apply { isFillViewport = true }
        val b = LinearLayout(c).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(Kit.dp(c, 20), Kit.dp(c, 8), Kit.dp(c, 20), Kit.dp(c, 28))
        }
        scroll.addView(b, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        body = b
        return root
    }

    override fun onResume() {
        super.onResume()
        if (reloadOnResume || !built) refresh()
    }

    override fun onDestroyView() {
        body = null
        built = false
        super.onDestroyView()
    }

    /** Muat ulang data lalu susun ulang tampilan. */
    protected fun refresh() {
        if (body == null) return
        built = true
        viewLifecycleOwner.lifecycleScope.launch {
            load()
            val box = body ?: return@launch
            box.removeAllViews()
            val cap = caption()
            if (cap.isNotEmpty()) box.add(Kit.muted(requireContext(), cap), top = 4)
            build(box)
        }
    }

    protected open suspend fun load() {}
    protected abstract fun build(body: LinearLayout)
}
