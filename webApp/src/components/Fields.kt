package tada.web.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import tada.core.utilities.filterAmount

@Composable
fun TextInput(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    required: Boolean = false,
    error: String? = null,
    enabled: Boolean = true,
    lines: Int = 1,
    hint: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val help = error ?: hint
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = modifier,
        label = { Text(if (required) "$label *" else label) },
        isError = error != null,
        supportingText = if (help != null) ({ Text(help) }) else null,
        enabled = enabled,
        singleLine = lines == 1,
        minLines = lines,
        trailingIcon = trailing,
    )
}

@Composable
fun AmountInput(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    enabled: Boolean = true,
) = TextInput(label, value, { onChange(filterAmount(it)) }, modifier, enabled = enabled)

/** চওড়া পর্দায় দুই কলাম, ছোট পর্দায় এক কলাম। */
@Composable
fun FieldGrid(vararg fields: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = if (maxWidth > 600.dp) 2 else 1
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            fields.toList().chunked(columns).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { field -> Box(Modifier.weight(1f)) { field() } }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary)
            content()
        }
    }
}

@Composable
fun AmountLine(label: String, value: String, strong: Boolean = false) {
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Text(label, fontWeight = if (strong) FontWeight.Bold else FontWeight.Normal)
        Text(value, fontWeight = if (strong) FontWeight.Bold else FontWeight.Normal)
    }
}
