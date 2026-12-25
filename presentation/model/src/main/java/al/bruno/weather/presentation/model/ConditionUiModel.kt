package al.bruno.weather.presentation.model

import al.bruno.domain.weather.model.Sky

data class ConditionUiModel(val sky: Sky, val isDay: Boolean)
