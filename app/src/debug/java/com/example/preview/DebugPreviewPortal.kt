package com.example.preview

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.ui.theme.SrmPrimary

/**
 * Debug-variant entry point into the temporary Screen Preview Gallery.
 * Double-gated by both the debug sourceSet and BuildConfig.DEBUG.
 */
object DebugPreviewPortal {
    @Composable
    fun TopBarButton(onClick: () -> Unit) {
        if (!BuildConfig.DEBUG) return
        Surface(
            color = SrmPrimary.copy(alpha = 0.16f),
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.dp, SrmPrimary.copy(alpha = 0.65f)),
            onClick = onClick,
            modifier = Modifier
                .padding(end = 6.dp)
                .testTag("topbar_debug_preview_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Preview,
                    contentDescription = "Open Debug Screen Preview Gallery",
                    tint = Color(0xFFFFD54F),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "PREVIEW",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFFD54F)
                )
            }
        }
    }

    @Composable
    fun Host(isOpen: Boolean, onClose: () -> Unit) {
        if (!BuildConfig.DEBUG || !isOpen) return
        DebugPreviewGalleryRoot(onExitGallery = onClose)
    }
}
