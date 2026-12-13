package com.wafeer.app.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wafeer.app.presentation.ui.theme.WafeerTheme
import com.wafeer.app.presentation.ui.theme.component.UnfoldActionFab
import com.wafeer.app.presentation.ui.theme.component.UnfoldFabAction
import kotlinx.coroutines.delay

/**
 * Debug builds only. Hosts the production unfold button in the toolbar position it ships in, and
 * loops it open and closed at normal speed and then at quarter speed so the motion can be
 * recorded from a real device. The component itself is the shipped one; nothing here is a mock.
 */
class UnfoldDemoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WafeerTheme {
                DemoScreen()
            }
        }
    }
}

@Composable
private fun DemoScreen() {
    var expanded by remember { mutableStateOf(false) }
    var speed by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(Unit) {
        while (true) {
            speed = 1f
            delay(600)
            expanded = true
            delay(1600)
            expanded = false
            delay(1400)
            speed = 4f
            expanded = true
            delay(4200)
            expanded = false
            delay(3200)
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
            ) {
                Text(
                    text = if (speed == 1f) "normal" else "quarter speed",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 12.dp),
                )
                UnfoldActionFab(
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    durationScale = speed,
                    actions = listOf(
                        UnfoldFabAction(
                            icon = Icons.Rounded.DocumentScanner,
                            label = "scan receipt",
                            onClick = {},
                        ),
                        UnfoldFabAction(
                            icon = Icons.Rounded.AutoAwesome,
                            label = "smart tools",
                            onClick = {},
                        ),
                        UnfoldFabAction(
                            icon = Icons.Rounded.History,
                            label = "history",
                            onClick = {},
                        ),
                        UnfoldFabAction(
                            icon = Icons.Rounded.Savings,
                            label = "pockets",
                            onClick = {},
                        ),
                    ),
                    contentDescription = "actions",
                )
            }
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
            )
        }
    }
}
