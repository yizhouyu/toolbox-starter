package com.example.toolbox.counter

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.runtime.Composable
import com.example.toolbox.core.Tool

/** What the home screen needs to know about this tool. The shell lists it in app/.../Tools.kt. */
object CounterTool : Tool {
    override val id = "counter"
    override val name = R.string.counter_name
    override val blurb = R.string.counter_blurb
    override val icon = Icons.Rounded.Add

    @Composable
    override fun Screen(back: () -> Unit) = CounterScreen(back)
}
