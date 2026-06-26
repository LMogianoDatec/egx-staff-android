package com.datec.egx.staff.feature.scanner.domain.model

sealed class ConfirmResult {
    object Registered : ConfirmResult()
    object AlreadyScanned : ConfirmResult()
    data class Failure(val message: String) : ConfirmResult()
}
