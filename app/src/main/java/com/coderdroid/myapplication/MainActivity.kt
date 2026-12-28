package com.coderdroid.myapplication

import android.content.ActivityNotFoundException
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coderdroid.myapplication.BubbleService

class MainActivity : ComponentActivity() {
    // Clipboard text waiting to be filled in after a bubble tap
    private var pasted by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { NoSaveTheme { ChatScreen(pasted) { pasted = null } } }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (hasWindowFocus()) pasteIfRequested()
    }

    // Android 10+ only allows reading the clipboard once the app has focus
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) pasteIfRequested()
    }

    private fun pasteIfRequested() {
        if (!intent.getBooleanExtra("paste", false)) return
        intent.removeExtra("paste")
        pasted = readClipboard(this)
    }
}

fun readClipboard(context: android.content.Context): String =
    context.getSystemService(ClipboardManager::class.java)
        .primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()

@Composable
fun NoSaveTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) darkColorScheme(
        primary = Color(0xFF35D07F), onPrimary = Color(0xFF062118),
        background = Color(0xFF0B1F1A), onBackground = Color(0xFFE6F5EC),
        secondaryContainer = Color(0xFF144D3A), onSecondaryContainer = Color(0xFFE6F5EC)
    ) else lightColorScheme(
        primary = Color(0xFF1FAF63), onPrimary = Color(0xFF062118),
        background = Color(0xFFF2F8F4), onBackground = Color(0xFF0C2B24),
        secondaryContainer = Color(0xFFD9FDD3), onSecondaryContainer = Color(0xFF0C2B24)
    )
    MaterialTheme(colorScheme = colors, content = content)
}

/** localLength is used to spot a code pasted without "+". 0 means lengths vary. */
data class Country(val flag: String, val name: String, val code: String, val localLength: Int)

val countries = listOf(
    Country("🇮🇳", "India", "91", 10),
    Country("🇺🇸", "USA / Canada", "1", 10),
    Country("🇬🇧", "United Kingdom", "44", 10),
    Country("🇦🇪", "UAE", "971", 9),
    Country("🇸🇦", "Saudi Arabia", "966", 9),
    Country("🇶🇦", "Qatar", "974", 8),
    Country("🇰🇼", "Kuwait", "965", 8),
    Country("🇴🇲", "Oman", "968", 8),
    Country("🇸🇬", "Singapore", "65", 8),
    Country("🇲🇾", "Malaysia", "60", 0),
    Country("🇦🇺", "Australia", "61", 9),
    Country("🇩🇪", "Germany", "49", 0),
    Country("🇫🇷", "France", "33", 9),
    Country("🇳🇵", "Nepal", "977", 10),
    Country("🇱🇰", "Sri Lanka", "94", 9),
    Country("🇧🇩", "Bangladesh", "880", 10),
    Country("🇵🇰", "Pakistan", "92", 10)
)

/** Finds a number in copied text and splits it into (country code, rest). */
fun splitPasted(text: String, currentCode: String): Pair<String, String>? {
    val clean = text.replace(Regex("\\p{Cf}"), "").replace('\u00A0', ' ').replace("(0)", "")
    val found = Regex("\\+?\\(?\\d[\\d ().-]{5,}\\d").find(clean)?.value ?: return null
    val digits = found.filter { it in '0'..'9' }
    if (found.startsWith("+") || digits.startsWith("00")) {
        val full = if (found.startsWith("+")) digits else digits.drop(2)
        val match = countries.sortedByDescending { it.code.length }.find { full.startsWith(it.code) }
        return if (match != null) match.code to full.removePrefix(match.code)
        else currentCode to "+$full"
    }
    // No "+": only strip a code when the length matches exactly
    val match = countries.find {
        it.code == currentCode && it.localLength > 0 &&
                digits.startsWith(it.code) && digits.length == it.code.length + it.localLength
    }
    return currentCode to if (match != null) digits.removePrefix(currentCode) else digits
}

/** Returns digits with country code, as wa.me expects. */
fun buildNumber(code: String, input: String): String {
    val raw = input.trim()
    val digits = raw.filter { it in '0'..'9' }
    return when {
        digits.isEmpty() -> ""
        raw.startsWith("+") -> digits
        digits.startsWith("00") -> digits.drop(2)
        else -> code + digits.trimStart('0')
    }
}

@Composable
fun ChatScreen(pasted: String?, onPasteDone: () -> Unit) {
    val context = LocalContext.current
    var code by rememberSaveable { mutableStateOf("91") }
    var phone by rememberSaveable { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }
    val number = buildNumber(code, phone)
    val valid = number.length in 8..15

    fun openChat() {
        if (!valid) return
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$number")))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "Install WhatsApp or a browser to open the chat", Toast.LENGTH_LONG).show()
        }
    }

    fun fill(text: String) {
        val result = splitPasted(text, code)
        if (result == null) {
            Toast.makeText(context, "Copy a phone number first", Toast.LENGTH_SHORT).show()
        } else {
            code = result.first
            phone = result.second
        }
    }

    LaunchedEffect(pasted) {
        if (pasted != null) {
            fill(pasted)
            onPasteDone()
        }
    }

    fun toggleBubble(on: Boolean) {
        val service = Intent(context, BubbleService::class.java)
        when {
            !on -> context.stopService(service)
            Settings.canDrawOverlays(context) -> ContextCompat.startForegroundService(context, service)
            else -> {
                Toast.makeText(context, "Allow display over other apps, then switch on again", Toast.LENGTH_LONG).show()
                context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:${context.packageName}")))
            }
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(24.dp))
            Text("Chat without\nsaving.", fontSize = 40.sp, lineHeight = 44.sp, fontWeight = FontWeight.Black)

            // Chat bubble showing exactly which number will open
            Text(
                if (number.isEmpty()) "Type or paste a number" else "+$number",
                modifier = Modifier
                    .background(
                        MaterialTheme.colorScheme.secondaryContainer,
                        RoundedCornerShape(20.dp, 20.dp, 20.dp, 4.dp)
                    )
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                fontSize = 20.sp, fontWeight = FontWeight.SemiBold
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.padding(top = 8.dp)) {
                    OutlinedButton(
                        onClick = { menuOpen = true },
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier.height(56.dp)
                    ) {
                        val flag = countries.find { it.code == code }?.flag.orEmpty()
                        Text("$flag +$code ▾", color = MaterialTheme.colorScheme.onBackground)
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        countries.forEach { c ->
                            DropdownMenuItem(
                                text = { Text("${c.flag}  ${c.name}  +${c.code}") },
                                onClick = { code = c.code; menuOpen = false }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = phone,
                    onValueChange = { v ->
                        // A jump of several characters means the text was pasted
                        if (v.length - phone.length > 1) fill(v)
                        else phone = v.filter { it.isDigit() || it in "+ -()" }.take(24)
                    },
                    label = { Text("Phone number") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { openChat() }),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Row {
                TextButton(onClick = { fill(readClipboard(context)) }) { Text("Paste number") }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { phone = "" }, enabled = phone.isNotEmpty()) { Text("Clear") }
            }

            Button(
                onClick = { openChat() },
                enabled = valid,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().height(60.dp)
            ) {
                Text("Text on WhatsApp", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Floating bubble", Modifier.weight(1f), fontSize = 16.sp)
                Switch(checked = BubbleService.running, onCheckedChange = { toggleBubble(it) })
            }
        }
    }
}