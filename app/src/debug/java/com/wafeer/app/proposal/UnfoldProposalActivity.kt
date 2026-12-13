package com.wafeer.app.proposal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.wafeer.app.presentation.ui.theme.WafeerTheme
import kotlinx.coroutines.delay

/**
 * Prototype only, debug builds only: the round button that unfolds downwards into a capsule of
 * actions, with a soft liquid overshoot instead of a menu popping in. It loops so it can be
 * recorded from a real device: open and close at normal speed, then the same pair at quarter speed.
 */
class UnfoldProposalActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WafeerTheme { ProposalScreen() } }
    }
}

private const val OPEN_MS = 460
private val LiquidEasing = CubicBezierEasing(0.30f, 1.30f, 0.45f, 1f)
private val CollapsedSize = 56.dp
private val ExpandedSize = 288.dp

@Composable
private fun ProposalScreen() {
    var open by remember { mutableStateOf(false) }
    var speed by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(Unit) {
        while (true) {
            speed = 1f
            open = true
            delay(1500)
            open = false
            delay(1100)
            speed = 0.25f
            open = true
            delay(3600)
            open = false
            delay(1600)
        }
    }

    val duration = (OPEN_MS / speed).toInt()
    val height by animateDpAsState(
        targetValue = if (open) ExpandedSize else CollapsedSize,
        animationSpec = tween(durationMillis = duration, easing = LiquidEasing),
        label = "capsuleHeight",
    )
    val iconAlpha by animateFloatAsState(
        targetValue = if (open) 1f else 0f,
        animationSpec = tween(durationMillis = (duration * 0.6f).toInt(), delayMillis = (duration * 0.25f).toInt()),
        label = "icons",
    )
    val markRotation by animateFloatAsState(
        targetValue = if (open) 90f else 0f,
        animationSpec = tween(durationMillis = duration, easing = LiquidEasing),
        label = "mark",
    )
    // A small horizontal squash while the capsule is mid-flight is what reads as liquid rather
    // than as a box growing: it swells wider as it overshoots, then settles.
    val overshoot = ((height - if (open) ExpandedSize else CollapsedSize) / CollapsedSize).coerceAtLeast(0f)

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(28.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest),
            ) {
                LiquidColumn(
                    open = open,
                    durationMs = duration,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(20.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            EditorBarRows()
            Spacer(Modifier.height(12.dp))
            SavingsRows()
        }
    }
}

@Composable
private fun LiquidColumn(open: Boolean, durationMs: Int, modifier: Modifier = Modifier) {
    val actions = listOf(Icons.Rounded.PersonOutline, Icons.Rounded.Search, Icons.Rounded.Settings)
    // Each circle owns its own progress, slightly behind the one below it, so they peel apart from
    // the anchor instead of appearing together.
    val progress = actions.indices.map { index ->
        animateFloatAsState(
            targetValue = if (open) 1f else 0f,
            animationSpec = tween(
                durationMillis = (durationMs * 0.8f).toInt(),
                delayMillis = if (open) (index * 55f * durationMs / 460f).toInt() else ((actions.size - 1 - index) * 30f * durationMs / 460f).toInt(),
                easing = LiquidEasing,
            ),
            label = "action$index",
        ).value
    }
    val gap by animateDpAsState(
        targetValue = if (open) 8.dp else 0.dp,
        animationSpec = tween(durationMillis = (durationMs * 0.8f).toInt(), easing = LiquidEasing),
        label = "gap",
    )

    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        actions.indices.reversed().forEach { index ->
            val p = progress[index]
            if (p > 0.01f) {
                Box(
                    Modifier
                        .size(44.dp)
                        .graphicsLayer {
                            scaleX = p
                            scaleY = p * (1f + 0.45f * (1f - p))
                        }
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = actions[index],
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = p),
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.height(gap))
            }
        }
        Box(
            Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Menu,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun FabAction(icon: ImageVector, alpha: Float) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha),
        modifier = Modifier.size(24.dp).graphicsLayer { this.alpha = alpha },
    )
}

@Composable
private fun EditorBarRows() {
    Column(Modifier.fillMaxWidth()) {
        Text(
            "قبل: زر مسح الفاتورة في شريط المحرر",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("إضافة معاملة", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                Icon(
                    Icons.Rounded.ReceiptLong,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "بعد: الزر اتشال، والمسح بقى في الزر العائم",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("إضافة معاملة", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

@Composable
private fun SavingsRows() {
    Column(Modifier.fillMaxWidth()) {
        Text(
            "قبل",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Rounded.Savings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("تفضيلات المدخرات", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        "نص المتبقي محفوظ، والتقريب شهري",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "بعد",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 6.dp),
        )
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("تفضيلات المدخرات", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        "نص المتبقي محفوظ، والتقريب شهري",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
