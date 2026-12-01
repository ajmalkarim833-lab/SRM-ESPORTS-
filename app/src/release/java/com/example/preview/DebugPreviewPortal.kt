package com.example.preview

import androidx.compose.runtime.Composable

/**
 * Release-variant no-op stub so no debug preview UI or sample data is ever compiled into production APKs.
 */
object DebugPreviewPortal {
    @Composable
    fun TopBarButton(onClick: () -> Unit) {
        // Intentionally empty in release builds
    }

    @Composable
    fun Host(isOpen: Boolean, onClose: () -> Unit) {
        // Intentionally empty in release builds
    }
}
