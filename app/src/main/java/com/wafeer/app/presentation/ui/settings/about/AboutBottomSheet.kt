package com.wafeer.app.presentation.ui.settings.about

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.foundation.background
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wafeer.app.BuildConfig
import com.wafeer.app.R
import com.wafeer.app.presentation.ui.theme.component.CustomPaddedListItem
import com.wafeer.app.presentation.ui.theme.component.PaddedListItemPosition
import com.wafeer.app.presentation.ui.theme.component.SettingsLeadingIcon
import com.wafeer.app.presentation.util.Utils.weakHapticFeedback
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutBottomSheet(
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val uriHandler = LocalUriHandler.current
    val view = LocalView.current
    val scrollState = rememberScrollState()

    var isAvatarPressed by remember { mutableStateOf(false) }
    val avatarScale by animateFloatAsState(
        targetValue = if (isAvatarPressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
        label = "avatarScale"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "avatar_cookie_rotation")
    val rotationDegrees by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 30000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cookie_rotation"
    )

    LaunchedEffect(Unit) {
        sheetState.show()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
                .padding(bottom = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Developer Avatar with rotating Material Expressive 12-sided cookie badge
            Box(
                modifier = Modifier
                    .scale(avatarScale)
                    .size(160.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        view.weakHapticFeedback()
                        isAvatarPressed = true
                    },
                contentAlignment = Alignment.Center
            ) {
                // Scalloped blob traced from his recording: r = R0 + A*cos(12*theta) with
                // R0 = 167.1 and A = 8.1 at his clip's scale, turning 30 degrees per 10 seconds.
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .graphicsLayer { rotationZ = rotationDegrees / 12f }
                        .clip(ScallopedBlobShape(lobes = 12, amplitude = 8.1f / 167.1f))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                )
                // Full art, not a crop: the portrait sits at about the blob's width and spills
                // below it, which is the look in his recording.
                Image(
                    painter = painterResource(id = R.drawable.img_developer_portrait),
                    contentDescription = stringResource(R.string.about_developer),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .width(158.dp)
                        .offset(y = 6.dp),
                )
            }

            LaunchedEffect(isAvatarPressed) {
                if (isAvatarPressed) {
                    kotlinx.coroutines.delay(180L)
                    isAvatarPressed = false
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Developer Name + Verified Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.about_developer_name),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Developer Title
            Text(
                text = stringResource(R.string.about_developer_title),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Version Chip
            AssistChip(
                onClick = {
                    view.weakHapticFeedback()
                    uriHandler.openUri("https://github.com/biZenX/Wafeer/releases")
                },
                label = {
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_launcher_foreground),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                ),
                border = null
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Action Items Group without showing direct URLs
            CustomPaddedListItem(
                onClick = {
                    view.weakHapticFeedback()
                    uriHandler.openUri("https://github.com/biZenX")
                },
                position = PaddedListItemPosition.First
            ) {
                SettingsLeadingIcon(icon = Icons.Rounded.Person)
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = stringResource(R.string.about_github_profile_title),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            CustomPaddedListItem(
                onClick = {
                    view.weakHapticFeedback()
                    uriHandler.openUri("https://github.com/biZenX/Wafeer")
                },
                position = PaddedListItemPosition.Middle
            ) {
                SettingsLeadingIcon(icon = Icons.Rounded.Code)
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = stringResource(R.string.about_repository_title),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            CustomPaddedListItem(
                onClick = {
                    view.weakHapticFeedback()
                    uriHandler.openUri("https://bizenx.github.io/Wafeer/")
                },
                position = PaddedListItemPosition.Middle
            ) {
                SettingsLeadingIcon(icon = Icons.Rounded.Language)
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = stringResource(R.string.about_website_title),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            CustomPaddedListItem(
                onClick = {
                    view.weakHapticFeedback()
                    uriHandler.openUri("https://github.com/biZenX/Wafeer/issues")
                },
                position = PaddedListItemPosition.Last
            ) {
                SettingsLeadingIcon(icon = Icons.Rounded.BugReport)
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = stringResource(R.string.about_issues_title),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

/**
 * Scalloped blob: a circle whose radius follows r = R0 * (1 + amplitude * cos(lobes * theta)).
 * The amplitude is expressed as a fraction of R0, so it scales with the composable's size.
 */
private class ScallopedBlobShape(
    private val lobes: Int = 12,
    private val amplitude: Float = 8.1f / 167.1f,
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density,
    ): Outline {
        val r0 = minOf(size.width, size.height) / 2f
        val cx = size.width / 2f
        val cy = size.height / 2f
        val path = Path()
        val steps = lobes * 24
        for (i in 0..steps) {
            val theta = (i.toFloat() / steps) * 2f * PI.toFloat()
            val r = r0 * (1f + amplitude * cos(lobes * theta))
            val x = cx + r * cos(theta)
            val y = cy + r * sin(theta)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}
