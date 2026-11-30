package com.example.taskly.ui.common

import com.example.taskly.domain.common.ApiError
import org.jetbrains.compose.resources.StringResource
import taskly.shared.generated.resources.*

fun ApiError.messageRes(): StringResource = when (this) {
    ApiError.InvalidCredentials -> Res.string.error_invalid_credentials
    ApiError.Network -> Res.string.error_network
    ApiError.Server -> Res.string.error_server
    ApiError.Unknown -> Res.string.error_unknown
}