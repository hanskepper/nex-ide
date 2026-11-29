package com.nexide.editor

import android.webkit.WebView
import androidx.compose.runtime.Composable
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun MonacoWebView() {
    AndroidView(factory = { context ->
        WebView(context).apply {
            loadUrl("file:///android_asset/editor/index.html")
        }
    })
}