package dev.ayanw.journalapp.util

import androidx.annotation.DrawableRes
import dev.ayanw.journalapp.R

enum class MoodList(
    val id: Int,
    @DrawableRes val icon: Int,
    val label: String,
) {
    GREAT(0, R.drawable.ic_mood_great, "GREAT"),
    GOOD(1, R.drawable.ic_mood_good, "GOOD"),
    CALM(2, R.drawable.ic_mood_calm, "CALM"),
    OKAY(3, R.drawable.ic_mood_okay, "OKAY"),
    TIRED(4, R.drawable.ic_mood_tired, "TIRED"),
    LOW(5, R.drawable.ic_mood_low, "LOW"),
    ANXIOUS(6, R.drawable.ic_mood_anxious, "ANXIOUS"),
    ANGRY(7, R.drawable.ic_mood_angry, "ANGRY"),
    SAD(8, R.drawable.ic_mood_sad, "SAD"),
    BAD(9, R.drawable.ic_mood_bad, "BAD"),
    ;

    companion object {
        fun fromId(id: Int): MoodList? = entries.firstOrNull { it.id == id }
    }
}
