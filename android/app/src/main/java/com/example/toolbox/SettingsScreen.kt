package com.example.toolbox

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.toolbox.core.Divider
import com.example.toolbox.core.Item
import com.example.toolbox.core.Page
import com.example.toolbox.core.Section

/** The version, and (only when updates are set up) "check for updates". A tool's own settings can go in its own screen. */
@Composable
fun SettingsScreen(updater: Updater, back: () -> Unit) {
    Page(stringResource(R.string.settings), back = back) {
        Section(stringResource(R.string.about)) {
            Item(stringResource(R.string.version, BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE))
            if (updater.enabled) {
                Divider()
                Item(stringResource(R.string.update_check), sub = if (updater.available == null) updater.message else "",
                    action = stringResource(if (updater.checking) R.string.update_checking else R.string.update_check_now)) {
                    updater.check()
                }
            }
        }
        if (updater.available != null) Box(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)) { UpdateCard(updater) }
    }
}
