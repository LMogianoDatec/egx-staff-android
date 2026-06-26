package com.datec.egx.staff.core.di

import com.datec.egx.staff.app.AppViewModel
import com.datec.egx.staff.core.networking.ApiClient
import com.datec.egx.staff.core.networking.interceptor.AuthInterceptor
import com.datec.egx.staff.core.networking.interceptor.RetryInterceptor
import com.datec.egx.staff.core.networking.interceptor.UnauthorizedInterceptor
import com.datec.egx.staff.core.storage.SecureStorage
import com.datec.egx.staff.feature.auth.data.datasource.AuthLocalDataSource
import com.datec.egx.staff.feature.auth.data.datasource.AuthRemoteDataSource
import com.datec.egx.staff.feature.auth.data.repository.AuthRepositoryImpl
import com.datec.egx.staff.feature.auth.domain.repository.AuthRepository
import com.datec.egx.staff.feature.auth.domain.usecase.LoadSessionUseCase
import com.datec.egx.staff.feature.auth.domain.usecase.LoginUseCase
import com.datec.egx.staff.feature.auth.domain.usecase.LogoutUseCase
import com.datec.egx.staff.feature.auth.presentation.LoginViewModel
import com.datec.egx.staff.feature.events.data.datasource.EventsRemoteDataSource
import com.datec.egx.staff.feature.events.data.repository.EventsRepositoryImpl
import com.datec.egx.staff.feature.events.domain.repository.EventsRepository
import com.datec.egx.staff.feature.events.domain.usecase.FetchAssignedEventsUseCase
import com.datec.egx.staff.feature.events.presentation.EventsViewModel
import com.datec.egx.staff.feature.scanner.data.datasource.ScannerRemoteDataSource
import com.datec.egx.staff.feature.scanner.data.repository.ScannerRepositoryImpl
import com.datec.egx.staff.feature.scanner.domain.repository.ScannerRepository
import com.datec.egx.staff.feature.scanner.domain.usecase.CheckAccessUseCase
import com.datec.egx.staff.feature.scanner.domain.usecase.ConfirmAttendanceUseCase
import com.datec.egx.staff.feature.scanner.presentation.ScannerViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

val appModule = module {

    // Core Storage
    single { SecureStorage(androidContext()) }

    // Core Networking
    single { AuthInterceptor(get()) }
    single { RetryInterceptor() }
    single { UnauthorizedInterceptor() }
    single { ApiClient(get(), get(), get()) }

    // Auth Data
    single { AuthRemoteDataSource(get()) }
    single { AuthLocalDataSource(get()) }
    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }

    // Auth UseCases
    single { LoginUseCase(get()) }
    single { LogoutUseCase(get()) }
    single { LoadSessionUseCase(get()) }

    // Events Data
    single { EventsRemoteDataSource(get()) }
    single<EventsRepository> { EventsRepositoryImpl(get()) }

    // Events UseCases
    single { FetchAssignedEventsUseCase(get()) }

    // Scanner Data
    single { ScannerRemoteDataSource(get()) }
    single<ScannerRepository> { ScannerRepositoryImpl(get()) }

    // Scanner UseCases
    single { CheckAccessUseCase(get()) }
    single { ConfirmAttendanceUseCase(get()) }

    // ViewModels
    viewModel { AppViewModel(get(), get()) }
    viewModel { LoginViewModel(get()) }
    viewModel { EventsViewModel(get()) }
    viewModel { (eventId: String, sessionId: String) -> ScannerViewModel(get(), get(), eventId, sessionId) }
}
