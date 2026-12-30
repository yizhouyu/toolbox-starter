package com.example.toolbox.core

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * One tool on the home screen. Each feature module has one object that implements this;
 * the shell lists them in app/.../Tools.kt.
 */
interface Tool {
    /** Short and stable: the shell remembers the open screen by it. */
    val id: String
    @get:StringRes val name: Int
    /** One line under the name on the home screen. */
    @get:StringRes val blurb: Int
    val icon: ImageVector

    /** The tool's whole screen. [back] returns to the home screen. */
    @Composable
    fun Screen(back: () -> Unit)
}
