package com.example.taskly.ui.common

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ListDetailLayout(
    hasSelection: Boolean,
    header: @Composable () -> Unit,
    list: @Composable (Modifier) -> Unit,
    detail: @Composable (Modifier, Boolean) -> Unit,
) {
    if (isTwoPaneLayout()) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) { header() }
            Row(Modifier.weight(1f).fillMaxWidth()) {
                list(Modifier.weight(0.45f).fillMaxHeight())
                detail(Modifier.weight(0.55f).fillMaxHeight(), false)
            }
        }
    } else if (!hasSelection) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) { header() }
            list(Modifier.weight(1f).fillMaxWidth())
        }
    } else {
        detail(Modifier.fillMaxSize(), true)
    }
}
