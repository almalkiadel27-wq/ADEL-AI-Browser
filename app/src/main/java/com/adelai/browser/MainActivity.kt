package com.adelai.browser

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var addressBar: EditText
    private lateinit var progress: ProgressBar
    private val ink = Color.rgb(15, 15, 30)
    private val panel = Color.rgb(29, 29, 48)
    private val coral = Color.rgb(240, 140, 94)
    private val cream = Color.rgb(247, 243, 233)
    private val muted = Color.rgb(177, 177, 194)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = ink
        window.navigationBarColor = ink
        buildBrowser()
        if (savedInstanceState == null) webView.loadUrl(HOME_URL)
        else webView.restoreState(savedInstanceState)
    }

    private fun rounded(color: Int, radius: Float = 18f) =
        GradientDrawable().apply { setColor(color); cornerRadius = radius }

    private fun buildBrowser() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setBackgroundColor(ink)
            setPadding(dp(16), dp(12), dp(16), dp(8))
        }
        val brandRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(2), dp(8), dp(2), dp(14))
        }
        brandRow.addView(TextView(this).apply {
            text = "ADEL AI"
            textSize = 22f
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            setTextColor(cream)
            letterSpacing = 0.08f
        })
        brandRow.addView(TextView(this).apply {
            text = "  ●"
            textSize = 12f
            setTextColor(coral)
        })
        brandRow.addView(TextView(this).apply {
            text = "  متصفحك، بمساحة أذكى"
            textSize = 12f
            setTextColor(muted)
        })
        root.addView(brandRow)

        val addressRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(panel, 22f)
            setPadding(dp(8), dp(4), dp(8), dp(4))
        }
        addressBar = EditText(this).apply {
            hint = "ابحث أو اكتب عنوان الموقع"
            textSize = 14f
            singleLine = true
            setTextColor(cream)
            setHintTextColor(muted)
            setPadding(dp(10), 0, dp(10), 0)
            setBackgroundColor(Color.TRANSPARENT)
            imeOptions = EditorInfo.IME_ACTION_GO
            layoutDirection = View.LAYOUT_DIRECTION_LTR
            setSelectAllOnFocus(true)
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_GO) {
                    navigate(addressBar.text.toString()); true
                } else false
            }
        }
        addressRow.addView(addressBar, LinearLayout.LayoutParams(0, dp(48), 1f))
        addressRow.addView(makeButton("اذهب", true) { navigate(addressBar.text.toString()) })
        root.addView(addressRow)

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(10), 0, dp(10))
        }
        controls.addView(makeButton("رجوع", false) { if (webView.canGoBack()) webView.goBack() })
        controls.addView(makeButton("تقدم", false) { if (webView.canGoForward()) webView.goForward() })
        controls.addView(makeButton("تحديث", false) { webView.reload() })
        controls.addView(makeButton("الرئيسية", false) { webView.loadUrl(HOME_URL) })
        root.addView(controls)

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progressTintList = android.content.res.ColorStateList.valueOf(coral)
            progressBackgroundTintList = android.content.res.ColorStateList.valueOf(panel)
            visibility = View.GONE
        }
        root.addView(progress, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(3)
        ))

        webView = WebView(this).apply {
            layoutDirection = View.LAYOUT_DIRECTION_LTR
            setBackgroundColor(Color.WHITE)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    addressBar.setText(url ?: "")
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    progress.progress = newProgress
                    progress.visibility = if (newProgress in 1..99) View.VISIBLE else View.GONE
                }
            }
        }
        root.addView(webView, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        setContentView(root)
    }

    private fun makeButton(label: String, primary: Boolean, action: () -> Unit) =
        Button(this).apply {
            text = label
            textSize = if (primary) 13f else 11f
            isAllCaps = false
            setTextColor(if (primary) ink else cream)
            background = rounded(if (primary) coral else panel, 16f)
            stateListAnimator = null
            minWidth = 0
            minimumWidth = 0
            setPadding(dp(13), 0, dp(13), 0)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(42)
            ).apply { marginStart = dp(4); marginEnd = dp(4) }
            setOnClickListener { action() }
        }

    private fun navigate(input: String) {
        val value = input.trim()
        if (value.isEmpty()) return
        val target = when {
            value.startsWith("https://") || value.startsWith("http://") -> value
            value.contains(" ") || !value.contains(".") ->
                "https://duckduckgo.com/?q=" + java.net.URLEncoder.encode(value, "UTF-8")
            else -> "https://$value"
        }
        webView.loadUrl(target)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    override fun onSaveInstanceState(outState: Bundle) {
        webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Android API")
    override fun onBackPressed() {
        if (this::webView.isInitialized && webView.canGoBack()) webView.goBack()
        else super.onBackPressed()
    }

    override fun onDestroy() {
        if (this::webView.isInitialized) webView.destroy()
        super.onDestroy()
    }

    companion object { private const val HOME_URL = "https://duckduckgo.com" }
}
