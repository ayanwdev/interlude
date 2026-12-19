package dev.ayanw.interlude.util.actions

sealed interface ActionEvent {
    data class Message(
        val text: String,
    ) : ActionEvent

    data class Undoable(
        val text: String,
        val onUndo: suspend () -> Unit,
    ) : ActionEvent
}
