package com.example.taskly.di

import com.example.taskly.data.AppSettings
import com.example.taskly.data.auth.service.AppAuthApiService
import com.example.taskly.data.auth.service.AuthApiService
import com.example.taskly.data.network.createHttpClient
import com.example.taskly.data.local.AppDatabase
import com.example.taskly.data.local.getRoomDatabase
import com.example.taskly.data.repository.AuthRepositoryImpl
import com.example.taskly.data.repository.CategoryRepositoryImpl
import com.example.taskly.data.repository.SavedTodoRepositoryImpl
import com.example.taskly.data.repository.OnboardingRepositoryImpl
import com.example.taskly.data.repository.TodoRepositoryImpl
import com.example.taskly.data.security.AppSecureStorage
import com.example.taskly.data.security.SecureStorage
import com.example.taskly.data.todo.service.AppTodoApiService
import com.example.taskly.data.todo.service.TodoApiService
import com.example.taskly.domain.common.ApiResult
import com.example.taskly.domain.repository.AuthRepository
import com.example.taskly.domain.repository.CategoryRepository
import com.example.taskly.domain.repository.SavedTodoRepository
import com.example.taskly.domain.repository.OnboardingRepository
import com.example.taskly.domain.repository.TodoRepository
import com.example.taskly.domain.usecase.AddCategoryUseCase
import com.example.taskly.domain.usecase.DeleteCategoryUseCase
import com.example.taskly.domain.usecase.GetCurrentUserUseCase
import com.example.taskly.domain.usecase.GetTodosPageUseCase
import com.example.taskly.domain.usecase.IsLoggedInUseCase
import com.example.taskly.domain.usecase.IsOnboardingCompletedUseCase
import com.example.taskly.domain.usecase.LoginUseCase
import com.example.taskly.domain.usecase.LogoutUseCase
import com.example.taskly.domain.usecase.ObserveCategoriesUseCase
import com.example.taskly.domain.usecase.ObserveSavedIdsUseCase
import com.example.taskly.domain.usecase.ObserveSavedTodosUseCase
import com.example.taskly.domain.usecase.RemoveSavedTodoUseCase
import com.example.taskly.domain.usecase.SetSavedTodoCategoryUseCase
import com.example.taskly.domain.usecase.SetSavedTodoCompletedUseCase
import com.example.taskly.domain.usecase.SetSavedTodoNoteUseCase
import com.example.taskly.domain.usecase.SetOnboardingCompletedUseCase
import com.example.taskly.domain.usecase.ToggleSavedTodoUseCase
import com.example.taskly.domain.usecase.ValidatePasswordUseCase
import com.example.taskly.domain.usecase.ValidateUsernameUseCase
import com.example.taskly.ui.auth.AuthViewModel
import com.example.taskly.ui.home.HomeViewModel
import com.example.taskly.ui.saved.SavedViewModel
import com.example.taskly.ui.onboarding.OnboardingViewModel
import com.russhwolf.settings.Settings
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

private const val PLAIN_CLIENT = "plainClient"
private const val API_CLIENT = "apiClient"

val dataModule = module {
    single<Settings> { Settings() }
    singleOf(::AppSettings)
    singleOf(::OnboardingRepositoryImpl) { bind<OnboardingRepository>() }
}

val secureModule = module {
    includes(platformModule)
    singleOf(::AppSecureStorage) { bind<SecureStorage>() }
}

val networkModule = module {
    includes(secureModule)

    single(named(PLAIN_CLIENT)) { createHttpClient() }

    single(named(API_CLIENT)) {
        val secureStorage: SecureStorage = get()
        createHttpClient {
            install(Auth) {
                bearer {
                    loadTokens {
                        BearerTokens(secureStorage.getAccessToken(), secureStorage.getRefreshToken())
                    }
                    refreshTokens {
                        val authRepository: AuthRepository = get()
                        when (authRepository.refresh()) {
                            is ApiResult.Success -> BearerTokens(
                                secureStorage.getAccessToken(),
                                secureStorage.getRefreshToken(),
                            )
                            is ApiResult.Failure -> {
                                authRepository.logout()
                                null
                            }
                        }
                    }
                    sendWithoutRequest { true }
                }
            }
        }
    }

    single<AuthApiService> {
        AppAuthApiService(plainClient = get(named(PLAIN_CLIENT)), apiClient = get(named(API_CLIENT)))
    }
    singleOf(::AuthRepositoryImpl) { bind<AuthRepository>() }
    single<TodoApiService> { AppTodoApiService(get(named(API_CLIENT))) }
    singleOf(::TodoRepositoryImpl) { bind<TodoRepository>() }
}

val databaseModule = module {
    includes(platformModule)

    single { getRoomDatabase(get()) }
    single { get<AppDatabase>().savedTodoDao() }
    single { get<AppDatabase>().categoryDao() }
    single { get<AppDatabase>().todoNoteDao() }

    singleOf(::SavedTodoRepositoryImpl) { bind<SavedTodoRepository>() }
    singleOf(::CategoryRepositoryImpl) { bind<CategoryRepository>() }
}

val appModule = module {
    includes(dataModule, networkModule, databaseModule)

    factoryOf(::IsOnboardingCompletedUseCase)
    factoryOf(::SetOnboardingCompletedUseCase)
    factoryOf(::ValidateUsernameUseCase)
    factoryOf(::ValidatePasswordUseCase)
    factoryOf(::LoginUseCase)
    factoryOf(::LogoutUseCase)
    factoryOf(::IsLoggedInUseCase)
    factoryOf(::GetCurrentUserUseCase)
    factoryOf(::GetTodosPageUseCase)
    factoryOf(::ObserveSavedTodosUseCase)
    factoryOf(::ObserveSavedIdsUseCase)
    factoryOf(::ToggleSavedTodoUseCase)
    factoryOf(::RemoveSavedTodoUseCase)
    factoryOf(::SetSavedTodoCompletedUseCase)
    factoryOf(::SetSavedTodoCategoryUseCase)
    factoryOf(::SetSavedTodoNoteUseCase)
    factoryOf(::ObserveCategoriesUseCase)
    factoryOf(::AddCategoryUseCase)
    factoryOf(::DeleteCategoryUseCase)

    viewModelOf(::OnboardingViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::AuthViewModel)
    viewModelOf(::SavedViewModel)
}