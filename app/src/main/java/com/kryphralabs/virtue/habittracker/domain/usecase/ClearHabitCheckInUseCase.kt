package com.kryphralabs.virtue.habittracker.domain.usecase
import com.kryphralabs.virtue.habittracker.domain.repository.HabitRepository
import javax.inject.Inject
class ClearHabitCheckInUseCase @Inject constructor(private val repository: HabitRepository) {
    suspend operator fun invoke(habitId: String, epochDay: Long) = repository.clearCompletion(habitId, epochDay)
}
