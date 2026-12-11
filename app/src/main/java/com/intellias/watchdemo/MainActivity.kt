package com.intellias.watchdemo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    /**
     * Counts the returns to the app. Each new value discards the remembered screen state, so the
     * screen is rebuilt from the store and the result list starts at the top again.
     */
    private var restarts by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // A recreated activity (for example after the system ended the process in the background)
        // continues the count, so the state it saved under the old value is not restored either.
        restarts = savedInstanceState?.getInt(KEY_RESTARTS)?.plus(1) ?: 0
        val store = AnswerStore(applicationContext)
        setContent { key(restarts) { WatchDemoApp(store) } }
    }

    /**
     * Runs only when the activity comes back after being stopped (side button, recents, sleep);
     * the first launch is untouched.
     */
    override fun onRestart() {
        super.onRestart()
        restarts++
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_RESTARTS, restarts)
    }

    private companion object {
        const val KEY_RESTARTS = "restarts"
    }
}
