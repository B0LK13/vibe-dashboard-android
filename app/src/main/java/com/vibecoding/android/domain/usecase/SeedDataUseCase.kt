package com.vibecoding.android.domain.usecase

import com.vibecoding.android.domain.model.AiPrompt
import com.vibecoding.android.domain.model.Goal
import com.vibecoding.android.domain.model.GoalPeriod
import com.vibecoding.android.domain.model.PromptStrategy
import com.vibecoding.android.domain.model.VibeType
import com.vibecoding.android.domain.repository.AiPromptRepository
import com.vibecoding.android.domain.repository.GoalRepository
import kotlinx.coroutines.flow.first
import java.time.Duration
import javax.inject.Inject

class SeedDataUseCase @Inject constructor(
    private val goalRepository: GoalRepository,
    private val aiPromptRepository: AiPromptRepository
) {
    suspend fun seedIfNeeded() {
        seedDefaultGoals()
        seedSamplePrompts()
    }

    private suspend fun seedDefaultGoals() {
        val activeGoals = goalRepository.getActiveGoalsStream().first()

        if (activeGoals.isEmpty()) {
            goalRepository.createGoal(
                Goal(
                    period = GoalPeriod.DAILY,
                    targetDuration = Duration.ofMinutes(90)
                )
            )
            goalRepository.createGoal(
                Goal(
                    period = GoalPeriod.WEEKLY,
                    targetDuration = Duration.ofHours(8)
                )
            )
            goalRepository.createGoal(
                Goal(
                    period = GoalPeriod.DAILY,
                    targetDuration = Duration.ofMinutes(45),
                    vibeType = VibeType.AI_PROMPTING
                )
            )
        }
    }

    private suspend fun seedSamplePrompts() {
        val existing = aiPromptRepository.getAllPromptsStream().first()

        if (existing.isEmpty()) {
            aiPromptRepository.createPrompt(
                AiPrompt(
                    title = "Refactor helper",
                    promptText = "Refactor the following function to be more idiomatic, testable, and concise. Explain each change.",
                    strategy = PromptStrategy.REFACTORING,
                    outcome = "Cleaned up 3 legacy methods and added unit tests.",
                    tags = listOf("refactoring", "kotlin", "best-practices")
                )
            )
            aiPromptRepository.createPrompt(
                AiPrompt(
                    title = "Bug pattern detector",
                    promptText = "I have a NullPointerException in this stack trace. Identify the most likely root cause and suggest a fix.",
                    strategy = PromptStrategy.DEBUG,
                    outcome = "Found unhandled null from API response.",
                    tags = listOf("debugging", "npe", "api")
                )
            )
            aiPromptRepository.createPrompt(
                AiPrompt(
                    title = "Feature starter",
                    promptText = "Generate a Kotlin data class, repository interface, and ViewModel skeleton for a new screen that displays a list of items.",
                    strategy = PromptStrategy.GENERATE,
                    outcome = "Scaffolded the entire feature in minutes.",
                    tags = listOf("boilerplate", "generate", "architecture")
                )
            )
        }
    }
}
