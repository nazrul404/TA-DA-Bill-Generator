package tada.web.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

private val Navy = Color(0xFF14315C)
private val Background = Color(0xFFF3F5F8)

private fun typography(font: FontFamily): Typography {
    val d = Typography()
    fun TextStyle.bn() = copy(fontFamily = font)
    return Typography(
        displayLarge = d.displayLarge.bn(), displayMedium = d.displayMedium.bn(), displaySmall = d.displaySmall.bn(),
        headlineLarge = d.headlineLarge.bn(), headlineMedium = d.headlineMedium.bn(), headlineSmall = d.headlineSmall.bn(),
        titleLarge = d.titleLarge.bn(), titleMedium = d.titleMedium.bn(), titleSmall = d.titleSmall.bn(),
        bodyLarge = d.bodyLarge.bn(), bodyMedium = d.bodyMedium.bn(), bodySmall = d.bodySmall.bn(),
        labelLarge = d.labelLarge.bn(), labelMedium = d.labelMedium.bn(), labelSmall = d.labelSmall.bn(),
    )
}

@Composable
fun App(font: FontFamily) {
    val state = remember { AppState() }
    val colors = lightColorScheme(primary = Navy, secondary = Navy, background = Background, surface = Color.White)

    MaterialTheme(colorScheme = colors, typography = typography(font)) {
        Surface(Modifier.fillMaxSize(), color = Background) {
            Box {
                BoxWithConstraints {
                    if (maxWidth > 840.dp) {
                        Row {
                            Column(Modifier.width(230.dp).fillMaxHeight().background(Navy).padding(12.dp)) {
                                Text("TD/DA বিল", color = Color.White, style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold, modifier = Modifier.padding(12.dp))
                                Nav(state)
                            }
                            Content(state)
                        }
                    } else {
                        Column {
                            Row(Modifier.fillMaxWidth().background(Navy).horizontalScroll(rememberScrollState()).padding(6.dp)) {
                                Nav(state)
                            }
                            Content(state)
                        }
                    }
                }
                if (state.message.isNotEmpty()) {
                    Snackbar(Modifier.align(Alignment.BottomCenter).padding(16.dp)) { Text(state.message) }
                    LaunchedEffect(state.message) { delay(3500); state.message = "" }
                }
            }
        }
        state.confirm?.let { c ->
            AlertDialog(
                onDismissRequest = { state.confirm = null },
                title = { Text(c.title) },
                text = { Text(c.text) },
                confirmButton = { Button({ state.confirm = null; c.action() }) { Text("হ্যাঁ, নিশ্চিত") } },
                dismissButton = { TextButton({ state.confirm = null }) { Text("বাতিল") } },
            )
        }
    }
}

@Composable
private fun Nav(state: AppState) {
    TextButton({ state.newBill() }) { Text("+ নতুন বিল তৈরি", color = Color.White, fontWeight = FontWeight.Bold) }
    Screen.entries.filter { it != Screen.EDIT }.forEach { s ->
        TextButton({ state.go(s) }) {
            Text(s.title, color = if (state.screen == s) Color.White else Color(0xFFB8C4D9),
                fontWeight = if (state.screen == s) FontWeight.Bold else FontWeight.Normal)
        }
    }
}

@Composable
private fun Content(state: AppState) {
    key(state.screen) {
        Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), contentAlignment = Alignment.TopCenter) {
            Column(Modifier.widthIn(max = 1200.dp).fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(state.screen.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                when (state.screen) {
                    Screen.DASHBOARD -> Dashboard(state)
                    Screen.BILLS -> BillList(state, null)
                    Screen.DRAFTS -> BillList(state, false)
                    Screen.FINAL -> BillList(state, true)
                    Screen.SETTINGS -> SettingsScreen(state)
                    Screen.EDIT -> BillForm(state)
                }
            }
        }
    }
}
