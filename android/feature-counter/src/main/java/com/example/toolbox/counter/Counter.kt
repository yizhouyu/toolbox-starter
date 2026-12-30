package com.example.toolbox.counter

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

/**
 * The count. [load] and [save] say where it is kept, so a test can keep it in a variable instead of on the phone.
 * [count] is Compose state: a screen that shows it redraws by itself when it changes.
 */
class Counter(load: () -> Int, private val save: (Int) -> Unit) {
    var count by mutableIntStateOf(load())
        private set

    fun plusOne() {
        count += 1
        save(count)
    }

    companion object {
        // Storage format: SharedPreferences file "counter", key "count" (an Int).
        // Installed phones already have it; renaming either one starts everyone at 0 again.
        fun onPhone(context: Context): Counter {
            val prefs = context.getSharedPreferences("counter", Context.MODE_PRIVATE)
            return Counter(load = { prefs.getInt("count", 0) }, save = { prefs.edit().putInt("count", it).apply() })
        }
    }
}
