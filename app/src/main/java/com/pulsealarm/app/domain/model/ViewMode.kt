package com.pulsealarm.app.domain.model

enum class ViewMode { SIDE, FRONT, UNKNOWN }

enum class SetupState {
    CHECKING, READY, WRONG_VIEW, TOO_FAR, TOO_CLOSE, NO_BODY
}
