package com.iquldev.titlemenufix.config

data class TitleMenuFixConfig(
    val hideFriends: Boolean = false,
    val hideLanguage: Boolean = false,
    val hideAccessibility: Boolean = false,
    val hideRealms: Boolean = false,
    val realmsGroupWithMultiplayer: Boolean = true,
    val disableAnimation: Boolean = false,
    val buttonStyle: ButtonStyle = ButtonStyle.CLASSIC_RECTANGULAR
)
