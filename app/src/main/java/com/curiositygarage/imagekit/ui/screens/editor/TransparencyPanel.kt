package com.curiositygarage.imagekit.ui.screens.editor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.curiositygarage.imagekit.R
import com.curiositygarage.imagekit.model.TransparencySettings
import com.curiositygarage.imagekit.ui.components.AdjustmentSlider
import com.curiositygarage.imagekit.ui.components.IosGroupedCard
import com.curiositygarage.imagekit.ui.theme.IosLabelSecondary
import com.curiositygarage.imagekit.ui.theme.IosSeparatorOpaque
import com.curiositygarage.imagekit.ui.theme.IosSystemGreen
import com.curiositygarage.imagekit.ui.theme.IosSystemRed

@Composable
fun TransparencyPanel(
    settings: TransparencySettings,
    detectedBackgroundColor: Int,
    onTransparencyChanged: (TransparencySettings) -> Unit,
    onCommitTransparency: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        IosGroupedCard(
            header = stringResource(R.string.transparent_panel_header),
            footer = stringResource(R.string.transparent_export_note)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.transparent_enable),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        ),
                        color = Color.White
                    )
                    Switch(
                        checked = settings.enabled,
                        onCheckedChange = { enabled ->
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onCommitTransparency()
                            onTransparencyChanged(settings.copy(enabled = enabled))
                        },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = IosSystemGreen,
                            checkedThumbColor = Color.White
                        ),
                        modifier = Modifier.testTag("transparent_enable_switch")
                    )
                }

                if (settings.enabled) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Spacer(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color(detectedBackgroundColor))
                                .border(0.5.dp, IosSeparatorOpaque, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.transparent_detected_bg),
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                            color = IosLabelSecondary
                        )
                    }
                }
            }
        }

        if (settings.enabled) {
            IosGroupedCard(header = stringResource(R.string.transparent_tuning_header)) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    AdjustmentSlider(
                        label = stringResource(R.string.transparent_tolerance),
                        value = settings.tolerance,
                        range = 0f..100f,
                        onValueChange = { onTransparencyChanged(settings.copy(tolerance = it)) },
                        valueLabel = "${settings.tolerance.toInt()}%"
                    )
                    AdjustmentSlider(
                        label = stringResource(R.string.transparent_edge_smooth),
                        value = settings.edgeSmooth,
                        range = 0f..100f,
                        onValueChange = { onTransparencyChanged(settings.copy(edgeSmooth = it)) },
                        valueLabel = "${settings.edgeSmooth.toInt()}%"
                    )
                }
            }

            TextButton(
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onCommitTransparency()
                    onTransparencyChanged(TransparencySettings())
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(
                    text = stringResource(R.string.transparent_reset),
                    color = IosSystemRed,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                )
            }
        }
    }
}