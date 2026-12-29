package com.arpit.floatlauncher.overlay.tools

import android.content.Context
import android.view.MotionEvent
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.arpit.floatlauncher.core.UrlDecision
import com.arpit.floatlauncher.core.UrlPolicy
import com.arpit.floatlauncher.overlay.FloatWindow
import com.arpit.floatlauncher.overlay.focusOnTouch
import com.arpit.floatlauncher.overlay.rememberDoneAction

/** A WebView that tells the window when the user touches it, so it can take keyboard focus. */
class FloatWebView(context: Context, private val onPressed: () -> Unit) : WebView(context) {
    override fun onCreateInputConnection(outAttrs: EditorInfo): InputConnection? {
        requestFocus()
        return super.onCreateInputConnection(outAttrs)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN) onPressed()
        return super.onTouchEvent(event)
    }
}

@Composable
fun BrowserTool(w: FloatWindow) {
    val context = LocalContext.current
    var address by rememberSaveable { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    var secure by remember { mutableStateOf(false) }
    var hasPage by remember { mutableStateOf(false) }
    var jsOn by rememberSaveable { mutableStateOf(false) }
    var canBack by remember { mutableStateOf(false) }
    var canForward by remember { mutableStateOf(false) }
    val done = rememberDoneAction(w)

    val web = remember(context) {
        FloatWebView(context) { w.textFocus(true) }.apply {
            settings.javaScriptEnabled = false
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.allowFileAccessFromFileURLs = false
            settings.allowUniversalAccessFromFileURLs = false
            settings.setSupportMultipleWindows(false)
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    // Only web pages load. Any other scheme (file, content, intent, ...) is stopped here.
                    val scheme = request.url?.scheme?.lowercase()
                    return scheme != "http" && scheme != "https"
                }

                override fun onPageStarted(view: WebView, url: String?, favicon: android.graphics.Bitmap?) {
                    hasPage = true
                    status = ""
                    secure = url?.startsWith("https://") == true
                    address = url ?: address
                }

                override fun onPageFinished(view: WebView, url: String?) {
                    canBack = view.canGoBack()
                    canForward = view.canGoForward()
                }

                override fun onReceivedError(view: WebView, request: WebResourceRequest, error: android.webkit.WebResourceError) {
                    if (request.isForMainFrame) status = "That page could not load."
                }
            }
        }
    }

    DisposableEffect(web) {
        onDispose {
            web.stopLoading()
            web.destroy()
        }
    }

    fun go() {
        when (val d = UrlPolicy.decide(address)) {
            is UrlDecision.Load -> {
                secure = d.secure
                status = ""
                web.loadUrl(d.url)
            }
            is UrlDecision.Search -> {
                status = "Searching for ${d.query}"
                web.loadUrl(d.url)
            }
            is UrlDecision.Blocked -> status = d.reason
            UrlDecision.Empty -> Unit
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            singleLine = true,
            label = { Text("Web address", fontSize = 11.sp) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(onGo = { go() }),
            textStyle = MaterialTheme.typography.bodySmall,
            modifier = Modifier.fillMaxWidth().focusOnTouch(w),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            FilledTonalButton(onClick = { go() }, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)) {
                Text("Go", fontSize = 12.sp)
            }
            TextButton(onClick = { if (web.canGoBack()) web.goBack() }, enabled = canBack) { Text("Back", fontSize = 12.sp) }
            TextButton(onClick = { if (web.canGoForward()) web.goForward() }, enabled = canForward) { Text("Fwd", fontSize = 12.sp) }
            TextButton(onClick = { web.reload() }, enabled = hasPage) { Text("Reload", fontSize = 12.sp) }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TextButton(onClick = {
                jsOn = !jsOn
                web.settings.javaScriptEnabled = jsOn
                if (hasPage) web.reload()
            }) {
                Text(if (jsOn) "JS on" else "JS off", fontSize = 12.sp)
            }
            Text(
                text = when {
                    !hasPage -> ""
                    secure -> "Secure"
                    else -> "Not secure"
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (secure) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
            )
            TextButton(onClick = done) { Text("Done", fontSize = 12.sp) }
        }
        if (status.isNotEmpty()) {
            Text(status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        AndroidView(
            factory = { web },
            modifier = Modifier.fillMaxWidth().weight(1f),
        )
    }
}
