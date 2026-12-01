package com.revyu.app.ui.create

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.revyu.app.core.studyplan.StudyPlanExplainer
import com.revyu.app.core.theme.RevyuTheme
import com.revyu.app.data.remote.GeneratedFlashcard
import com.revyu.app.data.remote.GeneratedQuestion
import com.revyu.app.data.remote.ReviewerBlock
import com.revyu.app.data.remote.ReviewerSection
import com.revyu.app.data.repository.GenerationPreviewState
import com.revyu.app.data.repository.GenerationStage
import com.revyu.app.ui.components.ErrorBanner
import com.revyu.app.ui.components.PrimaryButton
import com.revyu.app.ui.components.SecondaryButton
import kotlinx.coroutines.delay

@Composable
fun GeneratingScreen(
    viewModel: CreateStudySetViewModel,
    onDone: (String) -> Unit,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    apiKeySaved: Boolean,
    onApiKeySavedHandled: () -> Unit
) {
    LaunchedEffect(Unit) {
        if (viewModel.generationState is GenerationUiState.Idle) {
            viewModel.startGeneration()
        }
    }

    LaunchedEffect(apiKeySaved) {
        if (apiKeySaved) {
            viewModel.retryGeneration()
            onApiKeySavedHandled()
        }
    }

    val planNote = remember(viewModel.planPreview) { StudyPlanExplainer.explain(viewModel.planPreview) }

    GeneratingContent(
        generationState = viewModel.generationState,
        currentStep = viewModel.generationStep,
        preview = viewModel.preview,
        planNote = planNote,
        onRetry = { viewModel.retryGeneration() },
        onCancel = {
            viewModel.cancelGeneration()
            onBack()
        },
        onDone = onDone,
        onBack = onBack,
        onOpenSettings = onOpenSettings
    )
}

@Composable
fun GeneratingContent(
    generationState: GenerationUiState,
    onRetry: () -> Unit,
    onDone: (String) -> Unit,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    currentStep: String = "Reading your file",
    preview: GenerationPreviewState = GenerationPreviewState(),
    planNote: String? = null,
    onCancel: () -> Unit = {}
) {
    when (generationState) {
        is GenerationUiState.Failed -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                ErrorBanner(generationState.message, isRateLimit = generationState.isRateLimit)
                Spacer(Modifier.height(20.dp))
                PrimaryButton(
                    text = "Try again",
                    onClick = onRetry,
                    modifier = Modifier.fillMaxWidth()
                )
                if (generationState.isMissingApiKey) {
                    Spacer(Modifier.height(8.dp))
                    SecondaryButton(
                        text = "Open Settings",
                        onClick = onOpenSettings,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(Modifier.height(8.dp))
                SecondaryButton(text = "Back", onClick = onBack, modifier = Modifier.fillMaxWidth())
            }
        }
        else -> {
            val finished = generationState is GenerationUiState.Success
            if (generationState is GenerationUiState.Success) {
                LaunchedEffect(generationState.studySetId) {
                    delay(READY_BEAT_MILLIS)
                    onDone(generationState.studySetId)
                }
            }
            LiveBuildContent(
                preview = preview,
                currentStep = currentStep,
                planNote = planNote,
                finished = finished,
                onCancel = onCancel
            )
        }
    }
}

private const val READY_BEAT_MILLIS = 900L

@Composable
private fun LiveBuildContent(
    preview: GenerationPreviewState,
    currentStep: String,
    planNote: String?,
    finished: Boolean,
    onCancel: () -> Unit
) {
    var confirmCancel by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(tabFor(preview.stage)) }
    var userPickedTab by remember { mutableStateOf(false) }

    BackHandler(enabled = !finished) { confirmCancel = true }
    // Follow the AI from tab to tab until the student takes control by tapping one.
    LaunchedEffect(preview.stage) {
        if (!userPickedTab) selectedTab = tabFor(preview.stage)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 8.dp)
    ) {
        BuildHeader(
            title = if (finished) "Your study set is ready" else "Building your study set",
            subtitle = if (finished) "Opening it now…" else currentStep,
            startedAtMillis = preview.startedAtMillis,
            running = !finished
        )
        if (!planNote.isNullOrBlank() && !finished) {
            Spacer(Modifier.height(6.dp))
            Text(
                planNote,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3
            )
        }
        Spacer(Modifier.height(14.dp))
        StageStepper(stage = preview.stage, finished = finished)
        Spacer(Modifier.height(10.dp))

        val active = !finished
        TabRow(selectedTabIndex = selectedTab) {
            PreviewTab(
                selected = selectedTab == 0,
                label = "Reviewer · ${preview.sections.size}",
                working = active && preview.stage == GenerationStage.REVIEWER,
                onClick = { selectedTab = 0; userPickedTab = true }
            )
            PreviewTab(
                selected = selectedTab == 1,
                label = "Cards · ${countLabel(preview.flashcards.size, preview.flashcardTarget)}",
                working = active && preview.stage == GenerationStage.FLASHCARDS,
                onClick = { selectedTab = 1; userPickedTab = true }
            )
            PreviewTab(
                selected = selectedTab == 2,
                label = "Quiz · ${countLabel(preview.questions.size, preview.questionTarget)}",
                working = active && preview.stage == GenerationStage.QUESTIONS,
                onClick = { selectedTab = 2; userPickedTab = true }
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (selectedTab) {
                0 -> PreviewList(
                    items = preview.sections,
                    waitingMessage = if (active && preview.stage == GenerationStage.REVIEWER) {
                        if (preview.sections.isEmpty()) "Reading your material…" else "Writing the next section…"
                    } else null,
                    emptyNote = "The reviewer will appear here as it's written.",
                    itemContent = { section -> SectionCard(section) }
                )
                1 -> PreviewList(
                    items = preview.flashcards,
                    waitingMessage = if (active && preview.stage == GenerationStage.FLASHCARDS) {
                        if (preview.flashcards.isEmpty()) "Thinking up flashcards…" else "Writing the next card…"
                    } else null,
                    emptyNote = "Flashcards come after the reviewer.",
                    itemContent = { card -> FlashcardCard(card) }
                )
                else -> PreviewList(
                    items = preview.questions,
                    waitingMessage = if (active && preview.stage == GenerationStage.QUESTIONS) {
                        if (preview.questions.isEmpty()) "Drafting quiz questions…" else "Writing the next question…"
                    } else null,
                    emptyNote = "Quiz questions come last.",
                    itemContent = { question -> QuestionCard(question) }
                )
            }
        }

        if (!finished) {
            TextButton(onClick = { confirmCancel = true }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("Cancel")
            }
        }
    }

    if (confirmCancel) {
        AlertDialog(
            onDismissRequest = { confirmCancel = false },
            title = { Text("Stop building?") },
            text = { Text("Nothing from this study set will be saved.") },
            confirmButton = { TextButton(onClick = onCancel) { Text("Stop") } },
            dismissButton = { TextButton(onClick = { confirmCancel = false }) { Text("Keep going") } }
        )
    }
}

private fun tabFor(stage: GenerationStage): Int = when (stage) {
    GenerationStage.READING, GenerationStage.REVIEWER -> 0
    GenerationStage.FLASHCARDS -> 1
    GenerationStage.QUESTIONS -> 2
}

private fun countLabel(done: Int, target: Int): String =
    if (target > 0) "$done/$target" else "$done"

@Composable
private fun elapsedText(startedAtMillis: Long, running: Boolean): String {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(running) {
        while (running) {
            now = System.currentTimeMillis()
            delay(1_000)
        }
    }
    val seconds = ((now - startedAtMillis) / 1_000).coerceAtLeast(0)
    return "${seconds}s"
}

@Composable
private fun BuildHeader(title: String, subtitle: String, startedAtMillis: Long, running: Boolean) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            Text(
                elapsedText(startedAtMillis, running),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private enum class StepState { DONE, ACTIVE, PENDING }

@Composable
private fun StageStepper(stage: GenerationStage, finished: Boolean) {
    val steps = listOf(
        GenerationStage.READING to "Reading",
        GenerationStage.REVIEWER to "Reviewer",
        GenerationStage.FLASHCARDS to "Cards",
        GenerationStage.QUESTIONS to "Quiz"
    )
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        steps.forEach { (step, label) ->
            val state = when {
                finished || step.ordinal < stage.ordinal -> StepState.DONE
                step == stage -> StepState.ACTIVE
                else -> StepState.PENDING
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(
                            when (state) {
                                StepState.DONE -> MaterialTheme.colorScheme.primary
                                StepState.ACTIVE -> MaterialTheme.colorScheme.primaryContainer
                                StepState.PENDING -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    when (state) {
                        StepState.DONE -> Icon(
                            Icons.Filled.Check,
                            contentDescription = "$label done",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        StepState.ACTIVE -> CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        StepState.PENDING -> Unit
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (state == StepState.PENDING) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
            }
        }
    }
}

@Composable
private fun PreviewTab(selected: Boolean, label: String, working: Boolean, onClick: () -> Unit) {
    Tab(
        selected = selected,
        onClick = onClick,
        text = {
            Text(
                if (working) "$label ●" else label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1
            )
        }
    )
}

@Composable
private fun <T> PreviewList(
    items: List<T>,
    waitingMessage: String?,
    emptyNote: String,
    itemContent: @Composable (T) -> Unit
) {
    val listState = rememberLazyListState()
    val totalRows = items.size + if (waitingMessage != null) 1 else 0

    // Keep the newest item in view, unless the student has scrolled up to read.
    LaunchedEffect(totalRows) {
        if (totalRows == 0) return@LaunchedEffect
        val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
        if (lastVisible >= totalRows - 3) listState.animateScrollToItem(totalRows - 1)
    }

    if (items.isEmpty() && waitingMessage == null) {
        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(
                emptyNote,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        itemsIndexed(items, key = { index, _ -> "item-$index" }) { _, item ->
            SlideInItem { itemContent(item) }
        }
        if (waitingMessage != null) {
            item(key = "waiting") { WaitingCard(waitingMessage) }
        }
    }
}

@Composable
private fun SlideInItem(content: @Composable () -> Unit) {
    val visibleState = remember { MutableTransitionState(false).apply { targetState = true } }
    AnimatedVisibility(
        visibleState = visibleState,
        enter = fadeIn(tween(250)) + slideInVertically(tween(250)) { it / 4 }
    ) {
        content()
    }
}

@Composable
private fun WaitingCard(message: String) {
    val pulse = rememberInfiniteTransition(label = "waiting")
    val alpha by pulse.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "waitingAlpha"
    )
    Surface(
        modifier = Modifier.fillMaxWidth().alpha(alpha),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
            Text(message, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun PreviewCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            content()
        }
    }
}

/** The app turns "->" and " - " into arrows and dashes when it prints the reviewer; do the same here. */
private fun tidy(text: String): String = text.replace("->", "→").replace(" - ", " – ").trim()

@Composable
private fun SectionCard(section: ReviewerSection) {
    PreviewCard {
        if (section.heading.isNotBlank()) {
            Text(tidy(section.heading), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        section.blocks.forEach { block -> BlockView(block) }
    }
}

@Composable
private fun BlockView(block: ReviewerBlock) {
    val body = MaterialTheme.typography.bodyMedium
    when (block.type.uppercase()) {
        "DEFINITION" -> Text(
            buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(tidy(block.term.orEmpty())) }
                append(" — ")
                append(tidy(block.text.orEmpty()))
            },
            style = body
        )
        "SUBHEADING" -> Text(
            tidy(block.text.orEmpty()),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        "BULLETS" -> Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            block.items.forEach { Text("•  ${tidy(it)}", style = body) }
        }
        "STEPS" -> Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            block.items.forEachIndexed { index, item -> Text("${index + 1}.  ${tidy(item)}", style = body) }
        }
        "BOX" -> Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceVariant) {
            Column(modifier = Modifier.padding(10.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                block.items.forEach { Text(tidy(it), style = body) }
            }
        }
        "CALLOUT" -> Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.tertiaryContainer) {
            Text(
                tidy(block.text.orEmpty()),
                style = body,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.padding(10.dp).fillMaxWidth()
            )
        }
        "TABLE" -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (block.headers.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    block.headers.forEach {
                        Text(tidy(it), style = body, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    }
                }
                HorizontalDivider()
            }
            block.rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { cell -> Text(tidy(cell), style = body, modifier = Modifier.weight(1f)) }
                }
            }
        }
        else -> block.text?.takeIf { it.isNotBlank() }?.let { Text(tidy(it), style = body) }
    }
}

@Composable
private fun FlashcardCard(card: GeneratedFlashcard) {
    PreviewCard {
        Text(
            card.kind.lowercase().replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(tidy(card.front), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        HorizontalDivider()
        Text(tidy(card.back), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun QuestionCard(question: GeneratedQuestion) {
    PreviewCard {
        Text(
            question.type.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Text(tidy(question.prompt), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        if (question.options.isEmpty()) {
            Text(
                "Answer: ${question.correctAnswers.joinToString(", ")}",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            question.options.forEachIndexed { index, option ->
                val correct = option in question.correctAnswers
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "${'A' + index}.  ${tidy(option)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (correct) FontWeight.SemiBold else FontWeight.Normal,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (correct) {
                        Icon(
                            Icons.Filled.Check,
                            contentDescription = "Correct answer",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun sampleSection(heading: String) = ReviewerSection(
    topicId = "t1",
    heading = heading,
    blocks = listOf(
        ReviewerBlock(type = "DEFINITION", term = "Management", text = "the process of planning, organizing, leading and controlling"),
        ReviewerBlock(type = "BULLETS", items = listOf("Planning - set goals", "Organizing - arrange resources")),
        ReviewerBlock(type = "CALLOUT", kind = "REMEMBER", text = "Remember: POLC")
    )
)

@Preview(showBackground = true, heightDp = 780)
@Composable
private fun GeneratingScreenLivePreview() {
    RevyuTheme {
        GeneratingContent(
            generationState = GenerationUiState.InProgress,
            currentStep = "Writing reviewer",
            preview = GenerationPreviewState(
                stage = GenerationStage.REVIEWER,
                sections = listOf(sampleSection("Intro to Management"), sampleSection("Functions of Management")),
                flashcardTarget = 20,
                questionTarget = 30
            ),
            planNote = "Your exam is in 5 days. This set uses practice that makes you recall answers.",
            onRetry = {},
            onDone = {},
            onBack = {},
            onOpenSettings = {}
        )
    }
}

@Preview(showBackground = true, heightDp = 780)
@Composable
private fun GeneratingScreenCardsPreview() {
    RevyuTheme {
        GeneratingContent(
            generationState = GenerationUiState.InProgress,
            currentStep = "Making flashcards",
            preview = GenerationPreviewState(
                stage = GenerationStage.FLASHCARDS,
                sections = listOf(sampleSection("Intro to Management")),
                flashcards = listOf(
                    GeneratedFlashcard(front = "What is management?", back = "Planning, organizing, leading and controlling resources", kind = "TERM"),
                    GeneratedFlashcard(front = "Why does POLC matter?", back = "It gives managers a repeatable cycle of work", kind = "CONCEPT")
                ),
                flashcardTarget = 20,
                questionTarget = 30
            ),
            onRetry = {},
            onDone = {},
            onBack = {},
            onOpenSettings = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun GeneratingScreenFailedPreview() {
    RevyuTheme {
        GeneratingContent(
            generationState = GenerationUiState.Failed(
                message = "API rate limit reached. Please wait or check your settings.",
                isRateLimit = true,
                isMissingApiKey = true
            ),
            onRetry = {},
            onDone = {},
            onBack = {},
            onOpenSettings = {}
        )
    }
}