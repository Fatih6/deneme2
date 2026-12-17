package com.caliskanviptv.tv

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var rootLayout: FrameLayout
    private lateinit var webView: WebView
    private var customView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null
    private var lastBackPressMs: Long = 0L
    private val targetUrl = "https://ais-pre-2omsnepffqbpla4bidqk46-1027461561663.europe-west2.run.app"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemUI()

        rootLayout = FrameLayout(this)
        webView = WebView(this)
        rootLayout.addView(
            webView,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )
        setContentView(rootLayout)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            useWideViewPort = true
            loadWithOverviewMode = true
            userAgentString = userAgentString + " caliskanviptv-AndroidTV/1.0"
        }

        webView.isFocusable = true
        webView.isFocusableInTouchMode = true
        webView.requestFocus()

        webView.webViewClient = WebViewClient()
        webView.webChromeClient = object : WebChromeClient() {
            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                if (view == null || customView != null) {
                    callback?.onCustomViewHidden()
                    return
                }
                customView = view
                customViewCallback = callback
                webView.visibility = View.GONE
                rootLayout.addView(
                    view,
                    FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                    )
                )
                hideSystemUI()
            }

            override fun onHideCustomView() {
                exitCustomFullscreenView()
            }
        }
        webView.loadUrl(targetUrl)
    }

    private fun exitCustomFullscreenView() {
        customView?.let { rootLayout.removeView(it) }
        customView = null
        customViewCallback?.onCustomViewHidden()
        customViewCallback = null
        webView.visibility = View.VISIBLE
        hideSystemUI()
    }

    private fun dispatchWebKey(key: String) {
        val quotedKey = JSONObject.quote(key)
        webView.evaluateJavascript(
            "window.dispatchEvent(new KeyboardEvent('keydown', { key: " + quotedKey + ", bubbles: true }));",
            null
        )
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_BACK -> {
                    if (customView != null) {
                        exitCustomFullscreenView()
                        return true
                    }
                    webView.evaluateJavascript(
                        "(function(){return window.__caliskanHandleBack ? window.__caliskanHandleBack() : 'exit';})();"
                    ) { result ->
                        val status = result?.trim('"')
                        if (status == "exit" || status == "null") {
                            val now = System.currentTimeMillis()
                            if (now - lastBackPressMs < 2000) {
                                finish()
                            } else {
                                lastBackPressMs = now
                                Toast.makeText(
                                    this,
                                    getString(R.string.exit_prompt),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                    return true
                }
                KeyEvent.KEYCODE_CHANNEL_UP -> {
                    dispatchWebKey("ChannelUp")
                    return true
                }
                KeyEvent.KEYCODE_CHANNEL_DOWN -> {
                    dispatchWebKey("ChannelDown")
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
                KeyEvent.KEYCODE_MEDIA_PLAY,
                KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                    dispatchWebKey("MediaPlayPause")
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_NEXT -> {
                    dispatchWebKey("MediaTrackNext")
                    return true
                }
                KeyEvent.KEYCODE_MEDIA_PREVIOUS -> {
                    dispatchWebKey("MediaTrackPrevious")
                    return true
                }
                KeyEvent.KEYCODE_VOLUME_MUTE -> {
                    dispatchWebKey("m")
                    return true
                }
                KeyEvent.KEYCODE_INFO -> {
                    dispatchWebKey("Info")
                    return true
                }
                KeyEvent.KEYCODE_DPAD_CENTER -> {
                    dispatchWebKey("Enter")
                    return true
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemUI()
    }

    private fun hideSystemUI() {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_FULLSCREEN
        )
    }
}
