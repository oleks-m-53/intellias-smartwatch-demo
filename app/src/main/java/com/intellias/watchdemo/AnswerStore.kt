package com.intellias.watchdemo

import android.content.Context
import java.time.LocalDate

/** The stored answer: the face key and the date it was given. */
data class SavedAnswer(val key: String, val date: LocalDate)

/** Keeps the last answer in the app's private SharedPreferences file. */
class AnswerStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_FILE, Context.MODE_PRIVATE)

    /**
     * Returns the stored answer, or null when nothing is stored or the stored data is unreadable:
     * a missing value, a value of the wrong type (ClassCastException) or a bad date
     * (DateTimeParseException). A malformed file is loaded by Android as an empty map.
     */
    fun load(): SavedAnswer? = try {
        val key = prefs.getString(KEY_ANSWER, null)
        val date = prefs.getString(KEY_DATE, null)
        if (key == null || date == null) null else SavedAnswer(key, LocalDate.parse(date))
    } catch (e: RuntimeException) {
        null
    }

    /**
     * Stores the answer with today's date. commit() writes synchronously, so the answer is on disk
     * even if the app is force-stopped or the watch reboots right after the tap.
     */
    fun save(key: String) {
        prefs.edit()
            .putString(KEY_ANSWER, key)
            .putString(KEY_DATE, LocalDate.now().toString())
            .commit()
    }

    /** Removes the stored answer and its date, so the next opening shows the question. */
    fun clear() {
        prefs.edit()
            .remove(KEY_ANSWER)
            .remove(KEY_DATE)
            .commit()
    }

    private companion object {
        const val PREFS_FILE = "watch_demo"
        const val KEY_ANSWER = "answer"
        const val KEY_DATE = "answer_date"
    }
}
