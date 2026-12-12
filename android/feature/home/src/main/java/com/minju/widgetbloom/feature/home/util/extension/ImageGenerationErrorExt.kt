package com.minju.widgetbloom.feature.home.util.extension

import androidx.annotation.StringRes
import com.minju.widgetbloom.core.domain.entity.ImageGenerationError
import com.minju.widgetbloom.feature.home.R

/** 실패 종류마다 화면에 보일 안내 문구. */
@StringRes
internal fun ImageGenerationError.toMessageRes(): Int = when (this) {
    ImageGenerationError.InvalidPrompt -> R.string.home_error_invalid_prompt
    ImageGenerationError.DailyLimit -> R.string.home_error_daily_limit
    ImageGenerationError.Timeout -> R.string.home_error_timeout
    ImageGenerationError.Server -> R.string.home_error_server
    ImageGenerationError.Network -> R.string.home_error_network
}
