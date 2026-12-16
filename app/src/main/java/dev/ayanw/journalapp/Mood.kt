package dev.ayanw.journalapp

import androidx.annotation.DrawableRes

enum class Mood(
    val id: Int,
    @DrawableRes val icon: Int,
    val label: String,
) {
    GREAT(0, R.drawable.ic_mood_great, "Great"),
    GOOD(1, R.drawable.ic_mood_good, "Good"),
    CALM(2, R.drawable.ic_mood_calm, "Calm"),
    OKAY(3, R.drawable.ic_mood_okay, "Okay"),
    TIRED(4, R.drawable.ic_mood_tired, "Tired"),
    LOW(5, R.drawable.ic_mood_low, "Low"),
    ANXIOUS(6, R.drawable.ic_mood_anxious, "Anxious"),
    ANGRY(7, R.drawable.ic_mood_angry, "Angry"),
    SAD(8, R.drawable.ic_mood_sad, "Sad"),
    BAD(9, R.drawable.ic_mood_bad, "Bad"),
    ;

    companion object {
        fun fromId(id: Int): Mood? = entries.firstOrNull { it.id == id }
    }
}
