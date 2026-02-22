package com.martmists.nothingaichanger

import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.martmists.nothingaichanger.compose.AppTheme

class MainActivity : ComponentActivity() {
    private data class AIShareTarget(
        val label: String,
        val icon: Drawable?,
        val packageName: String,
        val className: String,
    ) {
        fun asInfo() = AIShareTargetInfo(packageName, className)
    }

    private data class AIShareTargetInfo(
        val packageName: String,
        val className: String,
    ) {
        companion object {
            val DEFAULT = AIShareTargetInfo("com.openai.chatgpt", "com.openai.chatgpt.MainActivity")
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val customProviders = setOf(
            AIShareTargetInfo.DEFAULT,
            AIShareTargetInfo(
                "com.google.android.apps.bard",
                "com.google.android.apps.bard.shellapp.BardEntryPointActivity"
            )
        )

        val shareIntents = Intent(Intent.ACTION_SEND).apply { type = "image/*" }
        val allActivities = packageManager.queryIntentActivities(
            shareIntents, 0
        ).map {
            AIShareTarget(
                it.loadLabel(packageManager).toString(),
                it.loadIcon(packageManager),
                it.activityInfo.packageName,
                it.activityInfo.name,
            )
        }.toSet()

        val customFiltered = allActivities.filter { it.asInfo() in customProviders }

        setContent {
            AppTheme {
                val colors = MaterialTheme.colorScheme
                val context = LocalContext.current

                @Suppress("DEPRECATION")  // LSPosed should un-deprecate this
                val prefsMaybe = remember {
                    try {
                        context.getSharedPreferences(PREFS_NAME, MODE_WORLD_READABLE)
                    } catch (e: SecurityException) {
                        null
                    }
                }

                prefsMaybe?.let { prefs ->
                    var showExperimental by rememberSaveable {
                        mutableStateOf(
                            prefs.getBoolean(
                                EXPERIMENTAL_MODE,
                                false
                            )
                        )
                    }
                    val shownEntries by remember {
                        derivedStateOf {
                            if (showExperimental) {
                                allActivities
                            } else {
                                customFiltered
                            }
                        }
                    }
                    var selected by remember {
                        mutableStateOf(
                            AIShareTargetInfo(
                                prefs.getString(PROVIDER_PACKAGE, AIShareTargetInfo.DEFAULT.packageName)!!,
                                prefs.getString(PROVIDER_CLASSNAME, AIShareTargetInfo.DEFAULT.className)!!,
                            )
                        )
                    }

                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Text(
                                        "Nothing AI Changer",
                                        style = MaterialTheme.typography.headlineSmall
                                    )
                                },
                                actions = {
                                    var menuExpanded by remember { mutableStateOf(false) }

                                    IconButton(onClick = { menuExpanded = true }) {
                                        Icon(
                                            imageVector = Icons.Default.Settings,
                                            contentDescription = "Open Settings"
                                        )
                                    }

                                    DropdownMenu(
                                        expanded = menuExpanded,
                                        onDismissRequest = { menuExpanded = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text("Show non-AI apps")
                                                    Spacer(Modifier.padding(12.dp))
                                                    Spacer(Modifier.weight(1f))
                                                    Switch(
                                                        checked = showExperimental,
                                                        onCheckedChange = {
                                                            showExperimental = it
                                                            prefs.edit().apply {
                                                                putBoolean(EXPERIMENTAL_MODE, it)
                                                                apply()
                                                            }
                                                        }
                                                    )
                                                }
                                            },
                                            onClick = { }
                                        )

                                        var changeIcon by rememberSaveable {
                                            mutableStateOf(
                                                prefs.getBoolean(
                                                    CHANGE_ICON,
                                                    false
                                                )
                                            )
                                        }
                                        DropdownMenuItem(
                                            text = {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text("Change icon")
                                                    Spacer(Modifier.padding(12.dp))
                                                    Spacer(Modifier.weight(1f))
                                                    Switch(
                                                        checked = changeIcon,
                                                        onCheckedChange = {
                                                            changeIcon = it
                                                            prefs.edit().apply {
                                                                putBoolean(CHANGE_ICON, it)
                                                                apply()
                                                            }
                                                        }
                                                    )
                                                }
                                            },
                                            onClick = { }
                                        )

                                        var screenshotsOnly by rememberSaveable {
                                            mutableStateOf(
                                                prefs.getBoolean(
                                                    SCREENSHOT_ONLY,
                                                    false
                                                )
                                            )
                                        }
                                        DropdownMenuItem(
                                            text = {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text("Screenshots only")
                                                    Spacer(Modifier.padding(12.dp))
                                                    Spacer(Modifier.weight(1f))
                                                    Switch(
                                                        checked = screenshotsOnly,
                                                        onCheckedChange = {
                                                            screenshotsOnly = it
                                                            prefs.edit().apply {
                                                                putBoolean(SCREENSHOT_ONLY, it)
                                                                apply()
                                                            }
                                                        }
                                                    )
                                                }
                                            },
                                            onClick = { }
                                        )
                                    }
                                }
                            )
                        }
                    ) { padding ->
                        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
                            items(shownEntries.sortedBy { it.label }) { entry ->
                                val border by animateDpAsState(if (entry.asInfo() == selected) 4.dp else 0.dp)
                                val borderColor by remember {
                                    derivedStateOf {
                                        if (border == 0.dp) Color.Transparent else colors.primary
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(border, borderColor, RoundedCornerShape(12.dp))
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            selected = entry.asInfo()
                                            prefs.edit().apply {
                                                putString(PROVIDER_PACKAGE, entry.packageName)
                                                putString(PROVIDER_CLASSNAME, entry.className)
                                                apply()
                                            }
                                        }
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    entry.icon?.let {
                                        Image(
                                            bitmap = it.toBitmap().asImageBitmap(),
                                            contentDescription = null,
                                            modifier = Modifier.size(40.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(16.dp))
                                    Column {
                                        Text(text = entry.label, style = MaterialTheme.typography.bodyLarge)
                                        Text(
                                            text = if (entry in customFiltered) "AI Provider" else "Generic Share",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                } ?: run {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.background(colors.errorContainer).padding(16.dp)) {
                            CompositionLocalProvider(
                                LocalTextStyle provides LocalTextStyle.current.copy(color = colors.error)
                            ) {
                                Text("Xposed module not active!")
                                Text("Make sure an Xposed backend like LSPosed is installed\nand the module is enabled.", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
