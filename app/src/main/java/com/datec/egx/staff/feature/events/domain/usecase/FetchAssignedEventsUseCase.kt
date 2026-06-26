package com.datec.egx.staff.feature.events.domain.usecase

import com.datec.egx.staff.feature.events.domain.model.Event
import com.datec.egx.staff.feature.events.domain.repository.EventsRepository

class FetchAssignedEventsUseCase(
    private val repository: EventsRepository
) {
    suspend operator fun invoke(): Result<List<Event>> = repository.fetchAssignedEvents()
}
