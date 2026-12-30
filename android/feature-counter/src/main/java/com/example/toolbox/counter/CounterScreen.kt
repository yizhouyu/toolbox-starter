package com.example.toolbox.counter

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toolbox.core.Page
import com.example.toolbox.core.Type

/** One big number. Tap anywhere on the card: +1. */
@Composable
fun CounterScreen(back: () -> Unit) {
    val context = LocalContext.current
    val counter = remember { Counter.onPhone(context) }

    Page(stringResource(R.string.counter_name), back = back) {
        Box(
            Modifier.fillMaxSize().padding(16.dp).clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable { counter.plusOne() },
            contentAlignment = Alignment.Center,
        ) {
            Text(counter.count.toString(), fontSize = 120.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(stringResource(R.string.counter_hint), fontSize = Type.body, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 32.dp))
        }
    }
}
