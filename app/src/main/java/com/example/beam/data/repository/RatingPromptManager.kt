package com.example.beam.data.repository

import android.content.Context
import android.content.SharedPreferences

enum class PromptAction {
    NOT_PROMPTED,
    RATED,
    SHARED,
    DISMISSED_PERMANENTLY,
    LATER
}

class RatingPromptManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("beam_rating_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_ACTION_COUNT = "transfer_action_count"
        private const val KEY_FIRST_LAUNCH = "first_launch_time"
        private const val KEY_LAST_PROMPT = "last_prompt_time"
        private const val KEY_PROMPT_STATUS = "prompt_status"
        private const val MIN_ACTIONS_BEFORE_PROMPT = 3
        private const val SEVEN_DAYS_MS = 7L * 24L * 60L * 60L * 1000L
    }

    init {
        if (!prefs.contains(KEY_FIRST_LAUNCH)) {
            prefs.edit().putLong(KEY_FIRST_LAUNCH, System.currentTimeMillis()).apply()
        }
    }

    fun recordSuccessfulAction() {
        val currentCount = prefs.getInt(KEY_ACTION_COUNT, 0)
        prefs.edit().putInt(KEY_ACTION_COUNT, currentCount + 1).apply()
    }

    fun shouldShowPrompt(): Boolean {
        val statusName = prefs.getString(KEY_PROMPT_STATUS, PromptAction.NOT_PROMPTED.name)
        val status = try { PromptAction.valueOf(statusName!!) } catch (e: Exception) { PromptAction.NOT_PROMPTED }

        if (status == PromptAction.RATED || status == PromptAction.SHARED || status == PromptAction.DISMISSED_PERMANENTLY) {
            return false
        }

        val actionCount = prefs.getInt(KEY_ACTION_COUNT, 0)
        if (actionCount < MIN_ACTIONS_BEFORE_PROMPT) {
            return false
        }

        val lastPromptTime = prefs.getLong(KEY_LAST_PROMPT, 0L)
        val currentTime = System.currentTimeMillis()

        if (status == PromptAction.LATER) {
            // Must wait at least 7 days before prompting again
            if (currentTime - lastPromptTime < SEVEN_DAYS_MS) {
                return false
            }
        }

        return true
    }

    fun setUserAction(action: PromptAction) {
        prefs.edit()
            .putString(KEY_PROMPT_STATUS, action.name)
            .putLong(KEY_LAST_PROMPT, System.currentTimeMillis())
            .apply()
    }
}
