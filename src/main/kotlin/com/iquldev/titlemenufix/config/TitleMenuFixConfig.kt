package com.iquldev.titlemenufix.config

data class TitleMenuFixConfig(
    val hideAllButtons: Boolean = false,
    val hideFriends: Boolean = false,
    val hideLanguage: Boolean = false,
    val hideAccessibility: Boolean = false,
    val buttonStyle: ButtonStyle = ButtonStyle.CLASSIC_RECTANGULAR
)
