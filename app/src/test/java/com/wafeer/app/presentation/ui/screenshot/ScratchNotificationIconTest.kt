package com.wafeer.app.presentation.ui.screenshot

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.ide.common.rendering.api.SessionParams
import com.wafeer.app.R
import org.junit.Rule
import org.junit.Test

/** Scratch: the notification mark, old next to new, at the size the shade draws it. */
class ScratchNotificationIconTest {

    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5,
        renderingMode = SessionParams.RenderingMode.SHRINK,
    )

    @Test
    fun notificationIconOldVsNew() {
        paparazzi.snapshot {
            Column(
                modifier = Modifier.background(Color(0xFF1A1A1A)).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("old", color = Color.White)
                    Image(painterResource(R.drawable.ic_notification_old), contentDescription = null, modifier = Modifier.size(24.dp))
                    Image(painterResource(R.drawable.ic_notification_old), contentDescription = null, modifier = Modifier.size(48.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("new", color = Color.White)
                    Image(painterResource(R.drawable.ic_notification), contentDescription = null, modifier = Modifier.size(24.dp))
                    Image(painterResource(R.drawable.ic_notification), contentDescription = null, modifier = Modifier.size(48.dp))
                }
            }
        }
    }
}
