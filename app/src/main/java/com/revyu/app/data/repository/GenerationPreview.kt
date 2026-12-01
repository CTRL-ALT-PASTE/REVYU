package com.revyu.app.data.repository

import com.revyu.app.data.remote.GeneratedFlashcard
import com.revyu.app.data.remote.GeneratedQuestion
import com.revyu.app.data.remote.ReviewerSection

/** The phases of building a Study Set, in the order the student sees them. */
enum class GenerationStage { READING, REVIEWER, FLASHCARDS, QUESTIONS }

enum class PreviewKind { REVIEWER, FLASHCARDS, QUESTIONS }

/** Things the generator tells the UI while it works, so the screen can show the set taking shape. */
sealed interface GenerationPreviewEvent {
    data class StageChanged(val stage: GenerationStage) : GenerationPreviewEvent

    /** A request is (re)starting, so anything previewed for [kind] so far should be cleared. */
    data class Reset(val kind: PreviewKind) : GenerationPreviewEvent

    data class SectionReady(val section: ReviewerSection) : GenerationPreviewEvent
    data class FlashcardReady(val card: GeneratedFlashcard) : GenerationPreviewEvent
    data class QuestionReady(val question: GeneratedQuestion) : GenerationPreviewEvent
}

/** Everything the live generating screen draws. Immutable: each event produces a new copy. */
data class GenerationPreviewState(
    val stage: GenerationStage = GenerationStage.READING,
    val sections: List<ReviewerSection> = emptyList(),
    val flashcards: List<GeneratedFlashcard> = emptyList(),
    val questions: List<GeneratedQuestion> = emptyList(),
    val flashcardTarget: Int = 0,
    val questionTarget: Int = 0,
    val startedAtMillis: Long = System.currentTimeMillis()
) {
    fun apply(event: GenerationPreviewEvent): GenerationPreviewState = when (event) {
        is GenerationPreviewEvent.StageChanged -> copy(stage = event.stage)
        is GenerationPreviewEvent.Reset -> when (event.kind) {
            PreviewKind.REVIEWER -> copy(sections = emptyList())
            PreviewKind.FLASHCARDS -> copy(flashcards = emptyList())
            PreviewKind.QUESTIONS -> copy(questions = emptyList())
        }
        is GenerationPreviewEvent.SectionReady -> copy(sections = sections + event.section)
        is GenerationPreviewEvent.FlashcardReady -> copy(flashcards = flashcards + event.card)
        is GenerationPreviewEvent.QuestionReady -> copy(questions = questions + event.question)
    }
}