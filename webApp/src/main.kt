@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class, kotlin.io.encoding.ExperimentalEncodingApi::class)

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.window.ComposeViewport
import kotlin.io.encoding.Base64
import tada.web.presentation.App
import tada.web.storage.fetchBase64
import tada.web.storage.hideLoading

fun main() {
    ComposeViewport(viewportContainerId = "app") {
        var regular by remember { mutableStateOf<String?>(null) }
        var bold by remember { mutableStateOf<String?>(null) }
        LaunchedEffect(Unit) {
            fetchBase64("fonts/HindSiliguri-Regular.ttf") { regular = it }
            fetchBase64("fonts/HindSiliguri-Bold.ttf") { bold = it }
        }
        val r = regular
        val b = bold
        if (r == null || b == null) {
            Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
        } else if (r.isEmpty() || b.isEmpty()) {
            LaunchedEffect(Unit) { hideLoading() }
            Text("Font load failed. Please reload.")
        } else {
            val font = remember {
                FontFamily(
                    Font("HindSiliguri-Regular", Base64.decode(r), FontWeight.Normal),
                    Font("HindSiliguri-Bold", Base64.decode(b), FontWeight.Bold),
                )
            }
            LaunchedEffect(Unit) { hideLoading() }
            App(font)
        }
    }
}
