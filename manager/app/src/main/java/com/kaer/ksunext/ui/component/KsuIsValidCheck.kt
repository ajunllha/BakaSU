package com.kaer.ksunext.ui.component

import androidx.compose.runtime.Composable
import com.kaer.ksunext.domain.model.KernelStatus

@Composable
inline fun KsuIsValid(
    status: KernelStatus,
    content: @Composable () -> Unit,
) {
    if (status.isFullFeatured) {
        content()
    }
}
