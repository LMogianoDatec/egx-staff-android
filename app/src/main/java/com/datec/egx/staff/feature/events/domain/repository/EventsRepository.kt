package com.datec.egx.staff.feature.events.domain.repository

import com.datec.egx.staff.feature.events.domain.model.Event

interface EventsRepository {
    suspend fun fetchAssignedEvents(): Result<List<Event>>
}
